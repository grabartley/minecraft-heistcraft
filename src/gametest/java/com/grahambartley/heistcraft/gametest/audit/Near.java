package com.grahambartley.heistcraft.gametest.audit;

record Near(int x, int y, int z, int across, int below, int above) {

  static Near around(final AuditFixture fixture, final int reach) {
    return new Near(fixture.x(), fixture.y(), fixture.z(), reach, reach, reach);
  }

  boolean holds(final long cell) {
    final int up = WalkMap.keyY(cell) - y;
    return Math.abs(WalkMap.keyX(cell) - x) <= across
        && Math.abs(WalkMap.keyZ(cell) - z) <= across
        && up >= -below
        && up <= above;
  }

  boolean reachedBy(final WalkMap map) {
    return map.reachesNear(x, y, z, across, below, above);
  }
}
