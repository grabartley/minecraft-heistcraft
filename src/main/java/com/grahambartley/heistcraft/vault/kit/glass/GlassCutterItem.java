package com.grahambartley.heistcraft.vault.kit.glass;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public final class GlassCutterItem extends Item {

  private static final int HOLD_TICKS = 72000;

  public GlassCutterItem(final Settings settings) {
    super(settings);
  }

  public static boolean worksUnheard(final Entity entity, final RegistryEntry<GameEvent> event) {
    return entity instanceof LivingEntity user
        && (event.matches(GameEvent.ITEM_INTERACT_START)
            || event.matches(GameEvent.ITEM_INTERACT_FINISH))
        && user.getActiveItem().getItem() instanceof GlassCutterItem;
  }

  @Override
  public ActionResult useOnBlock(final ItemUsageContext context) {
    final PlayerEntity player = context.getPlayer();
    if (player instanceof ServerPlayerEntity cutter) {
      final BlockHitResult hit =
          new BlockHitResult(context.getHitPos(), context.getSide(), context.getBlockPos(), false);
      return GlassCutting.start(cutter, context.getHand(), hit)
          ? ActionResult.CONSUME
          : ActionResult.PASS;
    }
    return player != null
            && GlassCutRules.cuts(context.getWorld().getBlockState(context.getBlockPos()))
        ? ActionResult.CONSUME
        : ActionResult.PASS;
  }

  @Override
  public boolean allowComponentsUpdateAnimation(
      final PlayerEntity player,
      final Hand hand,
      final ItemStack oldStack,
      final ItemStack newStack) {
    return false;
  }

  @Override
  public int getMaxUseTime(final ItemStack stack, final LivingEntity user) {
    return HOLD_TICKS;
  }

  @Override
  public void usageTick(
      final World world, final LivingEntity user, final ItemStack stack, final int ticksLeft) {
    if (user instanceof ServerPlayerEntity cutter) {
      GlassCutting.step(cutter);
    }
  }

  @Override
  public void onStoppedUsing(
      final ItemStack stack, final World world, final LivingEntity user, final int ticksLeft) {
    if (user instanceof ServerPlayerEntity cutter) {
      GlassCutting.stop(cutter);
    }
  }
}
