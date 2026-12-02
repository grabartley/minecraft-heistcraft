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
      if (type == VaultType.DEEP_RESERVE) {
        earned.add(DoorMilestone.RESERVE_ROBBED_QUIET);
      }
    }
    return List.copyOf(earned);
  }

  public static Optional<DoorMilestone> ofEscape(
      final VaultType type, final boolean failsafeBegun, final boolean fell) {
    if (!failsafeBegun || fell) {
      return Optional.empty();
    }
    return switch (type) {
      case CUSTOMS_HOUSE -> Optional.of(DoorMilestone.FLOOD_ESCAPED);
      case MINT -> Optional.of(DoorMilestone.POUR_ESCAPED);
      default -> Optional.empty();
    };
  }
}
