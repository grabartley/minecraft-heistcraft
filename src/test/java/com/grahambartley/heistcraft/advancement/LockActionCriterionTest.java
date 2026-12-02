package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockActionCriterionTest {

  @Test
  @DisplayName("locking is not fitting")
  void matchesOnlyTheActionAskedFor() {
    final LockActionCriterion.Conditions locking =
        new LockActionCriterion.Conditions(Optional.empty(), LockAction.LOCKED);

    assertTrue(locking.matches(LockAction.LOCKED));
    assertFalse(locking.matches(LockAction.FITTED));
  }
}
