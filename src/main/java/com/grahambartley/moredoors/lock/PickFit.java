package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.PickTier;

public enum PickFit {
  BETTER,
  MATCHED,
  ONE_UNDER,
  FAR_UNDER;

  public static final int BETTER_PICK_EXTRA_REACH = 4;
  public static final int FAR_UNDER_REACH = 2;
  public static final int FAR_UNDER_TICKS_TO_SLIP = 3;

  private static final int ONE_UNDER_WEAR_FACTOR = 2;
  private static final int FAR_UNDER_WEAR_FACTOR = 3;

  public static PickFit of(final PickTier lock, final PickTier rating) {
    final int gap = lock.ordinal() - rating.ordinal();
    if (gap < 0) {
      return BETTER;
    }
    return switch (gap) {
      case 0 -> MATCHED;
      case 1 -> ONE_UNDER;
      default -> FAR_UNDER;
    };
  }

  public PuzzleDifficulty applyTo(final PuzzleDifficulty lock) {
    return switch (this) {
      case MATCHED -> lock;
      case BETTER ->
          new PuzzleDifficulty(
              lock.sweetSpread(),
              Math.min(lock.reach() + BETTER_PICK_EXTRA_REACH, PuzzleDifficulty.WIDEST_REACH),
              lock.ticksToSlip(),
              lock.wearPerSlip());
      case ONE_UNDER ->
          new PuzzleDifficulty(
              lock.sweetSpread() / 2,
              Math.max(lock.reach() * 2 / 3, 1),
              Math.max(lock.ticksToSlip() * 2 / 3, 1),
              lock.wearPerSlip() * ONE_UNDER_WEAR_FACTOR);
      case FAR_UNDER ->
          new PuzzleDifficulty(
              0,
              FAR_UNDER_REACH,
              FAR_UNDER_TICKS_TO_SLIP,
              lock.wearPerSlip() * FAR_UNDER_WEAR_FACTOR);
    };
  }
}
