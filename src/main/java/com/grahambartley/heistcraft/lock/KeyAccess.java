package com.grahambartley.heistcraft.lock;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

public final class KeyAccess {

  private KeyAccess() {}

  public static boolean hasAccess(final PlayerEntity player, final UUID lockId) {
    return player != null && hasAccess(carried(player.getInventory()), lockId);
  }

  public static boolean hasAccess(final Iterable<ItemStack> stacks, final UUID lockId) {
    if (stacks == null || lockId == null) {
      return false;
    }
    for (final ItemStack stack : stacks) {
      if (grantsAccess(stack, lockId)) {
        return true;
      }
    }
    return false;
  }

  public static boolean isKey(final ItemStack stack) {
    return stack != null
        && !stack.isEmpty()
        && (stack.getItem() instanceof KeyItem || stack.getItem() instanceof KeyringItem);
  }

  public static boolean grantsAccess(final ItemStack stack, final UUID lockId) {
    if (stack == null || stack.isEmpty() || lockId == null) {
      return false;
    }
    if (stack.getItem() instanceof KeyItem) {
      return LockIdentity.matches(stack, lockId);
    }
    if (stack.getItem() instanceof KeyringItem) {
      return holdsMatchingKey(stack, lockId);
    }
    return false;
  }

  private static boolean holdsMatchingKey(final ItemStack keyring, final UUID lockId) {
    for (final ItemStack key : KeyringContents.of(keyring).keys()) {
      if (LockIdentity.matches(key, lockId)) {
        return true;
      }
    }
    return false;
  }

  private static List<ItemStack> carried(final PlayerInventory inventory) {
    final List<ItemStack> stacks = new ArrayList<>(inventory.main);
    stacks.addAll(inventory.offHand);
    return stacks;
  }
}
