package com.grahambartley.heistcraft.vault.kit.hook;

import com.grahambartley.heistcraft.downed.HiddenHands;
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

  public Optional<GrappleLedge> inReachOf(final PlayerEntity player) {
    return mayFire(player) ? GrappleLedge.lookedAt(player, range) : Optional.empty();
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    if (!mayFire(user)) {
      return TypedActionResult.fail(stack);
    }
    final Optional<GrappleLedge> ledge = inReachOf(user);
    if (user instanceof ServerPlayerEntity player
        && !ledge
            .filter(found -> GrapplingHooks.fire(player, hand, stack, found, range))
            .isPresent()) {
      GrapplingHooks.clank(player);
      return TypedActionResult.fail(stack);
    }
    return ledge.isPresent() ? TypedActionResult.consume(stack) : TypedActionResult.fail(stack);
  }

  @Override
  public boolean allowComponentsUpdateAnimation(
      final PlayerEntity player,
      final Hand hand,
      final ItemStack oldStack,
      final ItemStack newStack) {
    return false;
  }

  private static boolean mayFire(final PlayerEntity player) {
    return !player.isSpectator() && !HiddenHands.areTaken(player);
  }
}
