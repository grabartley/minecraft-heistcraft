package com.grahambartley.heistcraft.vault.kit.gear;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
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
import net.minecraft.util.UseAction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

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
    final Optional<PryTarget> target =
        PryTarget.of(context.getWorld().getBlockState(context.getBlockPos()));
    if (player == null
        || target.isEmpty()
        || !context.getWorld().canPlayerModifyAt(player, context.getBlockPos())) {
      return ActionResult.PASS;
    }
    if (!context.getWorld().isClient) {
      PRYING.put(player.getUuid(), new Prying(context.getBlockPos().toImmutable(), target.get()));
    }
    player.setCurrentHand(context.getHand());
    return ActionResult.CONSUME;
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
    final int held = HOLD_TICKS - ticksLeft;
    if (held >= prying.target().ticks()) {
      pry(server, prying.pos(), user, prying.target());
      stack.damage(1, user, LivingEntity.getSlotForHand(user.getActiveHand()));
      user.stopUsingItem();
    } else if (held % TICKS_BETWEEN_SCRAPES == 0) {
      server.playSound(
          null,
          prying.pos(),
          SoundEvents.ENTITY_ZOMBIE_ATTACK_IRON_DOOR,
          SoundCategory.PLAYERS,
          SCRAPE_VOLUME,
          SCRAPE_PITCH + server.random.nextFloat() * SCRAPE_PITCH_SPREAD);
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
    final HitResult hit = user.raycast(REACH, 0.0f, false);
    return hit instanceof BlockHitResult block
        && hit.getType() == HitResult.Type.BLOCK
        && block.getBlockPos().equals(prying.pos())
        && PryTarget.of(world.getBlockState(prying.pos())).equals(Optional.of(prying.target()));
  }

  public static void pry(
      final ServerWorld world,
      final BlockPos pos,
      final LivingEntity user,
      final PryTarget target) {
    final BlockState state = world.getBlockState(pos);
    if (target == PryTarget.SEWER_GRATE && state.contains(Properties.OPEN)) {
      world.setBlockState(pos, state.with(Properties.OPEN, true));
      world.playSound(
          null, pos, SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN, SoundCategory.BLOCKS, 1.0f, OPEN_PITCH);
    } else if (user instanceof ServerPlayerEntity player) {
      player.interactionManager.tryBreakBlock(pos);
    } else {
      world.breakBlock(pos, true, user);
    }
  }

  private record Prying(BlockPos pos, PryTarget target) {}
}
