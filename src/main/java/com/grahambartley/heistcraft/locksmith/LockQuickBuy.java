package com.grahambartley.heistcraft.locksmith;

import com.grahambartley.heistcraft.lock.KeyItem;
import com.grahambartley.heistcraft.lock.LockItem;
import com.grahambartley.heistcraft.lock.LockMinting;
import com.grahambartley.heistcraft.lock.MatchingKey;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public final class LockQuickBuy {

  public static final int OUTPUT_SLOT = 2;

  private LockQuickBuy() {}

  public static boolean hasNowhereToGo(final PlayerEntity player, final ItemStack result) {
    return result.getItem() instanceof LockItem && player.getInventory().getEmptySlot() < 0;
  }

  public static void mintBeforeTheCopy(final PlayerEntity player, final ItemStack result) {
    if (!player.getWorld().isClient()) {
      LockMinting.keyedIfLock(result);
    }
  }

  public static void handOverTheKey(final PlayerEntity player, final ItemStack bought) {
    if (!player.getWorld().isClient() && bought.getItem() instanceof LockItem) {
      MatchingKey.handTo(player, bought);
    }
  }

  public static boolean stopsAtOne(final ItemStack bought) {
    return bought.getItem() instanceof LockItem || bought.getItem() instanceof KeyItem;
  }
}
