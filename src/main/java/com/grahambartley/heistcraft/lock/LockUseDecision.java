package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.lock.pick.Lockpicks;
import com.grahambartley.heistcraft.lock.pick.PickDecision;
import java.util.Optional;
import net.minecraft.item.ItemStack;

public final class LockUseDecision {

  private LockUseDecision() {}

  public static LockOutcome decide(
      final ItemStack held,
      final Optional<DoorLock> fitted,
      final LockFitting fitting,
      final boolean holdingKey,
      final boolean keyFits,
      final LockConfig locks) {
    final LockOutcome application = LockApplication.decide(held, fitted, fitting);
    if (application != LockOutcome.PASS) {
      return locks.locksEnabled() ? application : LockOutcome.DISABLED;
    }
    if (!locks.locksEnabled() || fitted.isEmpty()) {
      return LockOutcome.PASS;
    }
    final LockOutcome interaction = LockInteraction.decide(fitted.get(), holdingKey, keyFits);
    if (interaction != LockOutcome.NO_KEY && interaction != LockOutcome.REFUSED) {
      return interaction;
    }
    final LockOutcome picking =
        PickDecision.decide(Lockpicks.isLockpick(held), fitted.get(), locks.lockpickingEnabled());
    return picking == LockOutcome.PASS ? interaction : picking;
  }
}
