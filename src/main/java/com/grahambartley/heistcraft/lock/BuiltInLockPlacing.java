package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

public record BuiltInLockPlacing(DoorLock lock, boolean givesKey) {

  public static Optional<BuiltInLockPlacing> plan(
      final Optional<UUID> itemId,
      final Optional<LockMetal> itemMetal,
      final boolean itemAlarmed,
      final BuiltInLockSlot slot,
      final HeistCraftConfig config,
      final Supplier<UUID> fresh) {
    final LockMetal configured = slot.metalIn(config.builtInLocks());
    final boolean startsLocked = config.builtInLocks().builtInStartsLocked();
    if (itemId.isPresent()) {
      return Optional.of(
          new BuiltInLockPlacing(
              new DoorLock(itemId.get(), itemMetal.orElse(configured), startsLocked, itemAlarmed),
              false));
    }
    if (!config.locks().locksEnabled() || !config.builtInLocks().builtInLocksEnabled()) {
      return Optional.empty();
    }
    return Optional.of(
        new BuiltInLockPlacing(new DoorLock(fresh.get(), configured, startsLocked), true));
  }
}
