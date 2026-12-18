package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.UseAction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class CrowbarItem extends Item {

  public static final double STRIKE_DAMAGE = 5.0;
  private static final double ATTACK_SPEED = 1.2;
  private static final double PLAYER_BASE_ATTACK_SPEED = 4.0;
  private static final int TICKS_BETWEEN_SCRAPES = 10;
  private static final int HOLD_TICKS = 72000;
  private static final double REACH = 4.5;
  private static final float SCRAPE_VOLUME = 0.35f;
  private static final float SCRAPE_PITCH = 1.6f;
  private static final float SCRAPE_PITCH_SPREAD = 0.2f;
  private static final float OPEN_PITCH = 0.8f;
  private static final Map<UUID, Prying> PRYING = new ConcurrentHashMap<>();

  public CrowbarItem(final Settings settings) {
    super(settings);
  }

  public static void register() {
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> PRYING.clear());
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> PRYING.remove(handler.getPlayer().getUuid()));
    UseBlockCallback.EVENT.register(CrowbarItem::pryBeforeTheBlockOpens);
  }

  static ActionResult pryBeforeTheBlockOpens(
      final PlayerEntity player, final World world, final Hand hand, final BlockHitResult hit) {
    final ItemStack stack = player.getStackInHand(hand);
    if (player.isSpectator() || !(stack.getItem() instanceof CrowbarItem)) {
      return ActionResult.PASS;
    }
    final ActionResult result = stack.useOnBlock(new ItemUsageContext(player, hand, hit));
    return world.isClient && result.isAccepted() ? ActionResult.SUCCESS : result;
  }

  public static AttributeModifiersComponent strikes() {
    return AttributeModifiersComponent.builder()
        .add(
            EntityAttributes.GENERIC_ATTACK_DAMAGE,
            new EntityAttributeModifier(
                BASE_ATTACK_DAMAGE_MODIFIER_ID,
                STRIKE_DAMAGE - 1.0,
                EntityAttributeModifier.Operation.ADD_VALUE),
            AttributeModifierSlot.MAINHAND)
        .add(
            EntityAttributes.GENERIC_ATTACK_SPEED,
            new EntityAttributeModifier(
                BASE_ATTACK_SPEED_MODIFIER_ID,
                ATTACK_SPEED - PLAYER_BASE_ATTACK_SPEED,
                EntityAttributeModifier.Operation.ADD_VALUE),
            AttributeModifierSlot.MAINHAND)
        .build();
  }

  @Override
  public ActionResult useOnBlock(final ItemUsageContext context) {
    final PlayerEntity player = context.getPlayer();
    final BlockState state = context.getWorld().getBlockState(context.getBlockPos());
    final Optional<PryTarget> target = PryTarget.of(state);
    if (player == null
        || target.isEmpty()
        || alreadyOpen(target.get(), state)
        || !context.getWorld().canPlayerModifyAt(player, context.getBlockPos())) {
      return ActionResult.PASS;
    }
    startPrying(player, context.getHand(), context.getBlockPos(), target.get());
    return ActionResult.CONSUME;
  }

  public static void startPrying(
      final PlayerEntity player, final Hand hand, final BlockPos pos, final PryTarget target) {
    if (!player.getWorld().isClient) {
      PRYING.put(
          player.getUuid(),
          new Prying(pos.toImmutable(), target, player.getWorld().getBlockState(pos)));
    }
    player.setCurrentHand(hand);
  }

  private static boolean opens(final PryTarget target, final BlockState state) {
    return target == PryTarget.SEWER_GRATE && state.contains(Properties.OPEN);
  }

  private static boolean alreadyOpen(final PryTarget target, final BlockState state) {
    return opens(target, state) && state.get(Properties.OPEN);
  }

  @Override
  public UseAction getUseAction(final ItemStack stack) {
    return UseAction.BRUSH;
  }

  @Override
  public int getMaxUseTime(final ItemStack stack, final LivingEntity user) {
    return HOLD_TICKS;
  }

  @Override
  public void usageTick(
      final World world, final LivingEntity user, final ItemStack stack, final int ticksLeft) {
    if (!(world instanceof ServerWorld server)) {
      return;
    }
    final Prying prying = PRYING.get(user.getUuid());
    if (prying == null || !stillOn(server, user, prying)) {
      user.stopUsingItem();
      return;
    }
    final int held = HOLD_TICKS - ticksLeft + 1;
    if (held >= prying.target().ticks()) {
      pry(server, prying.pos(), user, prying.target());
      stack.damage(1, user, LivingEntity.getSlotForHand(user.getActiveHand()));
      user.stopUsingItem();
    } else if (held % TICKS_BETWEEN_SCRAPES == 0) {
      SoundPlayer.shared()
          .atBlock(
              server,
              prying.pos(),
              SoundCue.block(
                      SoundEvents.ENTITY_ZOMBIE_ATTACK_IRON_DOOR,
                      SCRAPE_VOLUME,
                      SCRAPE_PITCH + server.random.nextFloat() * SCRAPE_PITCH_SPREAD)
                  .in(SoundCategory.PLAYERS));
    }
  }

  @Override
  public void onStoppedUsing(
      final ItemStack stack, final World world, final LivingEntity user, final int ticksLeft) {
    PRYING.remove(user.getUuid());
  }

  @Override
  public boolean postHit(
      final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
    return true;
  }

  @Override
  public void postDamageEntity(
      final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
    stack.damage(1, attacker, EquipmentSlot.MAINHAND);
  }

  private static boolean stillOn(
      final ServerWorld world, final LivingEntity user, final Prying prying) {
    final double reach =
        user instanceof PlayerEntity player ? player.getBlockInteractionRange() : REACH;
    final HitResult hit = user.raycast(reach, 0.0f, false);
    return hit instanceof BlockHitResult block
        && hit.getType() == HitResult.Type.BLOCK
        && block.getBlockPos().equals(prying.pos())
        && world.getBlockState(prying.pos()).equals(prying.state());
  }

  public static void pry(
      final ServerWorld world,
      final BlockPos pos,
      final LivingEntity user,
      final PryTarget target) {
    final BlockState state = world.getBlockState(pos);
    if (opens(target, state)) {
      world.setBlockState(pos, state.with(Properties.OPEN, true));
      world.emitGameEvent(user, GameEvent.BLOCK_OPEN, pos);
      SoundPlayer.shared()
          .atBlock(
              world, pos, SoundCue.block(SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN, 1.0f, OPEN_PITCH));
    } else if (user instanceof ServerPlayerEntity player) {
      player.interactionManager.tryBreakBlock(pos);
    } else {
      world.breakBlock(pos, true, user);
    }
  }

  private record Prying(BlockPos pos, PryTarget target, BlockState state) {}
}
