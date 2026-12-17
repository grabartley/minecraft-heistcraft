package com.grahambartley.heistcraft.advancement;

import com.grahambartley.heistcraft.vault.VaultType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class HeistMilestones {

  private HeistMilestones() {}

  public static List<DoorMilestone> ofTopPrize(final VaultType type, final boolean clean) {
    final List<DoorMilestone> earned = new ArrayList<>();
    if (clean) {
      earned.add(DoorMilestone.VAULT_ROBBED_CLEAN);
      type.milestones().quietTopPrize().ifPresent(earned::add);
    }
    return List.copyOf(earned);
  }

  public static Optional<DoorMilestone> ofEscape(
      final VaultType type, final boolean failsafeBegun, final boolean fell) {
    return !failsafeBegun || fell ? Optional.empty() : type.milestones().escape();
  }
}
