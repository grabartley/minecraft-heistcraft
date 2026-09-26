package com.grahambartley.moredoors.lock;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

public final class Lockpicks {

  private Lockpicks() {}

  public static boolean isLockpick(final ItemStack stack) {
    return stack != null && !stack.isEmpty() && stack.getItem() instanceof LockpickItem;
  }

  public static boolean chip(final PlayerEntity player, final int wear) {
    if (player == null || player.isCreative() || wear <= 0) {
      return false;
    }
    final ItemStack pick = heldPick(player);
    if (pick.isEmpty()) {
      return false;
    }
    final int worn = pick.getDamage() + wear;
    if (worn >= pick.getMaxDamage()) {
      pick.decrement(1);
      return true;
    }
    pick.setDamage(worn);
    return false;
  }

  public static float condition(final PlayerEntity player) {
    final ItemStack pick = player == null ? ItemStack.EMPTY : heldPick(player);
    if (pick.isEmpty() || pick.getMaxDamage() <= 0) {
      return 0.0f;
    }
    return 1.0f - (float) pick.getDamage() / pick.getMaxDamage();
  }

  static ItemStack heldPick(final PlayerEntity player) {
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
