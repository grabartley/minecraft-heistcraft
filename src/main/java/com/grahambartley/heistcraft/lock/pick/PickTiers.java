package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Optional;

public final class PickTiers {

  private PickTiers() {}

  public static Optional<PickTier> of(final LockMetal metal) {
    if (metal == null) {
      return Optional.empty();
    }
    return switch (metal) {
      case GOLD -> Optional.of(PickTier.GOLD);
      case COPPER -> Optional.of(PickTier.COPPER);
      case IRON -> Optional.of(PickTier.IRON);
      case DIAMOND -> Optional.of(PickTier.DIAMOND);
      case NETHERITE -> Optional.empty();
    };
  }

  public static boolean isPickable(final LockMetal metal) {
    return of(metal).isPresent();
  }
}
