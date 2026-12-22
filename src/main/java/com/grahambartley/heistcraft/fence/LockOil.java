package com.grahambartley.heistcraft.fence;

import com.grahambartley.heistcraft.lock.pick.PuzzleAttempt;
import com.grahambartley.heistcraft.lock.pick.PuzzleEvents;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

public final class LockOil {

  private static final float EASES_AT = 0.75f;

  private LockOil() {}

  public static void register() {
    PuzzleEvents.STRAINED.register(LockOil::easing);
  }

  public static int easing(final ServerPlayerEntity player, final PuzzleAttempt attempt) {
    if (attempt.strainProgress() < EASES_AT) {
      return 0;
    }
    final PlayerInventory inventory = player.getInventory();
    for (int slot = 0; slot < inventory.size(); slot++) {
      final ItemStack stack = inventory.getStack(slot);
      if (stack.isOf(Fences.lockOil())) {
        stack.decrementUnlessCreative(1, player);
        return attempt.strain();
      }
    }
    return 0;
  }
}
