package com.grahambartley.moredoors.gametest.audit;

public enum GroundKind {
  FLAT,
  SLOPED,
  SHORE,
  NETHER;

  private static final int FLAT_RANGE = 3;

  public static GroundKind of(final int lowest, final int highest, final boolean water) {
    if (water) {
      return SHORE;
    }
    return highest - lowest <= FLAT_RANGE ? FLAT : SLOPED;
  }
}
