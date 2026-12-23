package com.grahambartley.heistcraft.advancement;

import com.grahambartley.heistcraft.vault.VaultType;
import java.util.Optional;

public final class HeistMilestones {

  private HeistMilestones() {}

  public static Optional<DoorMilestone> ofTopPrize(final VaultType type, final boolean quiet) {
    return quiet ? type.milestones().quietTopPrize() : Optional.empty();
  }

  public static Optional<DoorMilestone> ofGetaway(final boolean quietRun) {
    return quietRun ? Optional.of(DoorMilestone.VAULT_ROBBED_QUIET) : Optional.empty();
  }

  public static Optional<DoorMilestone> ofEscape(
      final VaultType type, final boolean failsafeBegun, final boolean fell) {
    return !failsafeBegun || fell ? Optional.empty() : type.milestones().escape();
  }
}
