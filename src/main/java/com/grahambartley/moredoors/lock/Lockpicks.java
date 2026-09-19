package com.grahambartley.moredoors.lock;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

public final class Lockpicks {

  private Lockpicks() {}

  public static boolean isLockpick(final ItemStack stack) {
    return stack != null && !stack.isEmpty() && stack.getItem() instanceof LockpickItem;
  }

  public static boolean snapOne(
      final PlayerEntity player, final float breakChance, final double roll) {
    return PickBreakage.breaks(breakChance, roll) && breakOne(player);
  }

  public static boolean breakOne(final PlayerEntity player) {
    if (player == null || player.isCreative()) {
      return false;
    }
    if (isLockpick(player.getMainHandStack())) {
      player.getMainHandStack().decrement(1);
      return true;
    }
    final PlayerInventory inventory = player.getInventory();
    for (int slot = 0; slot < inventory.size(); slot++) {
      final ItemStack stack = inventory.getStack(slot);
      if (isLockpick(stack)) {
        stack.decrement(1);
        return true;
      }
    }
    return false;
  }
}
