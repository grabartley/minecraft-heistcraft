package com.grahambartley.heistcraft.vault.bag;

import java.util.function.BooleanSupplier;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public final class HeavyPickup {

  private static final int REMINDER_TICKS = 20;

  private HeavyPickup() {}

  public static boolean pickUp(
      final ItemEntity item,
      final PlayerEntity player,
      final ItemStack stack,
      final BooleanSupplier carryLoose) {
    if (!HeavyLoot.needsBagAt(item.getBlockPos(), player, stack)) {
      return carryLoose.getAsBoolean();
    }
    if (HeavyLoot.stow(player, ItemStack.EMPTY, stack) > 0) {
      return true;
    }
    if (item.age % REMINDER_TICKS == 0) {
      HeavyLoot.explain(player, ItemStack.EMPTY);
    }
    return false;
  }
}
