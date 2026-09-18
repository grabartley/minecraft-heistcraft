package com.grahambartley.moredoors.lock;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.item.ItemStack;

public final class LockIdentity {

  private LockIdentity() {}

  public static Optional<UUID> of(final ItemStack stack) {
    if (stack == null || stack.isEmpty()) {
      return Optional.empty();
    }
    return Optional.ofNullable(stack.get(LockComponents.lockId()));
  }

  public static void stamp(final ItemStack stack, final UUID id) {
    if (stack == null || stack.isEmpty() || id == null) {
      return;
    }
    stack.set(LockComponents.lockId(), id);
  }

  public static boolean matches(final ItemStack stack, final UUID lockId) {
    return lockId != null && of(stack).filter(lockId::equals).isPresent();
  }

  public static boolean opens(final ItemStack key, final ItemStack lock) {
    return of(lock).filter(id -> matches(key, id)).isPresent();
  }
}
