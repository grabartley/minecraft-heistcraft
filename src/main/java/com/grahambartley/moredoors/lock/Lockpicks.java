package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.PickTier;
import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.Stats;

public final class Lockpicks {

  private Lockpicks() {}

  public static boolean isLockpick(final ItemStack stack) {
    return stack != null && !stack.isEmpty() && stack.getItem() instanceof LockpickItem;
  }

  public static Optional<PickTier> ratingOf(final ItemStack stack) {
    return stack != null && stack.getItem() instanceof LockpickItem pick
        ? Optional.of(pick.rating())
        : Optional.empty();
  }

  public static boolean isRated(final ItemStack stack, final PickTier rating) {
    return ratingOf(stack).filter(rating::equals).isPresent();
  }

  public static boolean scrapes(final PlayerEntity player) {
    return player == null
        || !(heldPick(player).getItem() instanceof LockpickItem pick)
        || pick.scrapes();
  }

  public static boolean chip(final PlayerEntity player, final int wear) {
    if (!(player instanceof ServerPlayerEntity picker) || wear <= 0) {
      return false;
    }
    final ItemStack pick = heldPick(picker);
    if (pick.isEmpty()) {
      return false;
    }
    pick.damage(
        wear,
        picker.getServerWorld(),
        picker,
        item -> picker.incrementStat(Stats.BROKEN.getOrCreateStat(item)));
    picker.playerScreenHandler.sendContentUpdates();
    return pick.isEmpty();
  }

  public static ItemStack heldPick(final PlayerEntity player) {
    if (isLockpick(player.getMainHandStack())) {
      return player.getMainHandStack();
    }
    final PlayerInventory inventory = player.getInventory();
    for (int slot = 0; slot < inventory.size(); slot++) {
      if (isLockpick(inventory.getStack(slot))) {
        return inventory.getStack(slot);
      }
    }
    return ItemStack.EMPTY;
  }
}
