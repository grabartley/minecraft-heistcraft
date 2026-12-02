package com.grahambartley.heistcraft.config;

import java.util.Optional;

public record DoorBounds(int minHeight, int maxHeight, int minWidth, int maxWidth) {

  public static final int LOWEST_HEIGHT = 2;
  public static final int NARROWEST_WIDTH = 1;

  public DoorBounds clamped() {
    final int ceilingHeight = Math.max(maxHeight, LOWEST_HEIGHT);
    final int ceilingWidth = Math.max(maxWidth, NARROWEST_WIDTH);
    return new DoorBounds(
        Math.min(Math.max(minHeight, LOWEST_HEIGHT), ceilingHeight),
        ceilingHeight,
        Math.min(Math.max(minWidth, NARROWEST_WIDTH), ceilingWidth),
        ceilingWidth);
  }

  public Optional<BoundsViolation> violation() {
    if (minHeight < LOWEST_HEIGHT || maxHeight < LOWEST_HEIGHT) {
      return Optional.of(BoundsViolation.HEIGHT_BELOW_FLOOR);
    }
    if (minWidth < NARROWEST_WIDTH || maxWidth < NARROWEST_WIDTH) {
      return Optional.of(BoundsViolation.WIDTH_BELOW_FLOOR);
    }
    if (minHeight > maxHeight) {
      return Optional.of(BoundsViolation.MIN_HEIGHT_ABOVE_MAX_HEIGHT);
    }
    if (minWidth > maxWidth) {
      return Optional.of(BoundsViolation.MIN_WIDTH_ABOVE_MAX_WIDTH);
    }
    return Optional.empty();
  }
}
