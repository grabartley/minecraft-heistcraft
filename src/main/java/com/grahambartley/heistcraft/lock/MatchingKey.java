package com.grahambartley.heistcraft.lock;

import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public final class MatchingKey {

  private MatchingKey() {}

  public static ItemStack forLock(final ItemStack lock) {
    if (lock == null || !(lock.getItem() instanceof LockItem locked)) {
      return ItemStack.EMPTY;
    }
    return LockIdentity.of(lock).map(id -> cut(locked.metal(), id)).orElse(ItemStack.EMPTY);
  }

  public static void handTo(final PlayerEntity player, final ItemStack lock) {
    player.getInventory().offerOrDrop(forLock(lock));
  }

  public static void handTo(final PlayerEntity player, final LockMetal metal, final UUID lockId) {
    player.getInventory().offerOrDrop(cut(metal, lockId));
  }

  public static ItemStack cut(final LockMetal metal, final UUID lockId) {
    final ItemStack key = new ItemStack(LockItems.key(metal));
    LockIdentity.stamp(key, lockId);
    return key;
  }
}
