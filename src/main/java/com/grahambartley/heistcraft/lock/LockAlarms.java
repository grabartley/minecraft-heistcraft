package com.grahambartley.heistcraft.lock;

import net.minecraft.item.ItemStack;

public final class LockAlarms {

  private LockAlarms() {}

  public static boolean isFitted(final ItemStack stack) {
    return stack != null && !stack.isEmpty() && stack.getOrDefault(LockComponents.alarmed(), false);
  }

  public static void fit(final ItemStack stack) {
    stack.set(LockComponents.alarmed(), true);
  }
}
