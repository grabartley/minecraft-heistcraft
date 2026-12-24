package com.grahambartley.heistcraft.vault.kit.hook;

import com.grahambartley.shared.grapple.api.GrappleLedge;
import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class GrapplingHookItem extends Item {

  private final double range;

  public GrapplingHookItem(final Settings settings, final double range) {
    super(settings);
    this.range = range;
  }

  double range() {
    return range;
  }

  public Optional<GrappleLedge> inReachOf(final PlayerEntity player) {
    return GrapplingHooks.mayBePulled(player) && !player.hasVehicle()
        ? GrappleLedge.lookedAt(player, range)
        : Optional.empty();
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    final boolean fires =
        user instanceof ServerPlayerEntity player
            ? GrapplingHooks.use(player, hand, stack, this)
            : inReachOf(user).isPresent();
    return fires ? TypedActionResult.consume(stack) : TypedActionResult.fail(stack);
  }

  @Override
  public boolean allowComponentsUpdateAnimation(
      final PlayerEntity player,
      final Hand hand,
      final ItemStack oldStack,
      final ItemStack newStack) {
    return false;
  }
}
