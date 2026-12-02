package com.grahambartley.heistcraft.lock;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.item.ItemStack;

public final class LockMinting {

  private LockMinting() {}

  public static UUID mint(final ItemStack lock) {
    return mint(lock, UUID::randomUUID);
  }

  public static ItemStack keyedIfLock(final ItemStack stack) {
    if (stack.getItem() instanceof LockItem) {
      mint(stack);
    }
    return stack;
  }

  public static UUID mint(final ItemStack lock, final Supplier<UUID> fresh) {
    return LockIdentity.of(lock)
        .orElseGet(
            () -> {
              final UUID minted = fresh.get();
              LockIdentity.stamp(lock, minted);
              return minted;
            });
  }
}
