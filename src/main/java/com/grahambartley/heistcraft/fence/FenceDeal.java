package com.grahambartley.heistcraft.fence;

import com.grahambartley.heistcraft.vault.VaultType;
import java.util.Optional;

public record FenceDeal(
    int level, FenceGood good, Optional<VaultType> survey, int emeralds, int stock) {

  static FenceDeal of(final int level, final FenceGood good, final int emeralds, final int stock) {
    return new FenceDeal(level, good, Optional.empty(), emeralds, stock);
  }

  static FenceDeal survey(final int level, final VaultType type, final int emeralds) {
    return new FenceDeal(level, FenceGood.SURVEY_MAP, Optional.of(type), emeralds, 2);
  }

  private static final int[] XP_BY_LEVEL = {2, 10, 20, 30, 30};

  public int merchantXp() {
    return good == FenceGood.LAUNDERED_EMERALDS ? 0 : XP_BY_LEVEL[level - 1];
  }

  FenceDeal priced(final int scaled) {
    return new FenceDeal(level, good, survey, scaled, stock);
  }
}
