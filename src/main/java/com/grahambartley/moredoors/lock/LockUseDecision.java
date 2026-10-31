package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.LockConfig;
import java.util.Optional;
import net.minecraft.item.ItemStack;

public final class LockUseDecision {

  private LockUseDecision() {}

  public static LockOutcome decide(
      final ItemStack held,
      final Optional<DoorLock> fitted,
      final LockFitting fitting,
      final boolean sneaking,
      final boolean hasMatchingKey,
      final LockConfig locks) {
    final LockOutcome application =
        sneaking && fitted.isPresent()
            ? LockOutcome.PASS
            : LockApplication.decide(held, fitted, fitting);
    if (application != LockOutcome.PASS) {
      return locks.locksEnabled() ? application : LockOutcome.DISABLED;
    }
    if (!locks.locksEnabled() || fitted.isEmpty()) {
      return LockOutcome.PASS;
    }
    final LockOutcome interaction = LockInteraction.decide(fitted.get(), sneaking, hasMatchingKey);
    if (interaction != LockOutcome.NO_KEY) {
      return interaction;
    }
    final LockOutcome picking =
        PickDecision.decide(Lockpicks.isLockpick(held), fitted.get(), locks.lockpickingEnabled());
    return picking == LockOutcome.PASS ? interaction : picking;
  }
}
