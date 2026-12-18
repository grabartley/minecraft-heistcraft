package com.grahambartley.heistcraft.gametest.audit;

import java.util.List;

final class StairRule {

  private static final double WALK_RISE = Stride.STEP;
  private static final int LOOK_ABOVE = 3;
  private static final int LOOK_BELOW = 2;
  private static final double NO_FLOOR = Double.NEGATIVE_INFINITY;
  private static final int HEADROOM = 2;

  private StairRule() {}

  static void check(final AuditSite site) {
    final AuditGrid open = site.openScene();
    final List<WalkMap> maps = site.waysWalked();
    open.forEachCell(
        (x, y, z, cell) -> {
          if (isTread(cell) && !isBuried(open, x, y, z) && isWalked(maps, x, y, z)) {
            tread(site, open, x, y, z, cell, flightLength(open, x, y, z, cell));
          }
        });
  }

  private static boolean isBuried(final AuditGrid open, final int x, final int y, final int z) {
    final AuditCell above = open.at(x, y + 1, z);
    return above.shape().isFull() || above.named("_stairs");
  }

  private static boolean isWalked(final List<WalkMap> maps, final int x, final int y, final int z) {
    for (final WalkMap map : maps) {
      if (map.reachesNear(x, y, z, 1, 0, 1)) {
        return true;
      }
    }
    return false;
  }

  private static boolean isTread(final AuditCell cell) {
    return cell.named("_stairs") && "bottom".equals(cell.property("half"));
  }

  private static boolean climbsWith(final AuditCell cell, final AuditCell other) {
    return isTread(other) && other.property("facing").equals(cell.property("facing"));
  }

  private static int flightLength(
      final AuditGrid open, final int x, final int y, final int z, final AuditCell cell) {
    final String up = cell.property("facing");
    final int dx = Compass.dx(up);
    final int dz = Compass.dz(up);
    int length = 1;
    for (int k = 1; climbsWith(cell, open.at(x + dx * k, y + k, z + dz * k)); k++) {
      length++;
    }
    for (int k = 1; climbsWith(cell, open.at(x - dx * k, y - k, z - dz * k)); k++) {
      length++;
    }
    return length;
  }

  private static double surfaceFacing(
      final AuditGrid open, final int x, final int y, final int z, final String walkingToward) {
    for (int level = y + LOOK_ABOVE; level >= y - LOOK_BELOW; level--) {
      final AuditCell cell = open.at(x, level, z);
      if (cell.hasBody() && !cell.named("_door")) {
        if (isTread(cell)) {
          return level + (cell.property("facing").equals(walkingToward) ? 0.5 : 1.0);
        }
        return level + cell.shape().top() / BlockShape.UNIT;
      }
    }
    return NO_FLOOR;
  }

  private static void tread(
      final AuditSite site,
      final AuditGrid open,
      final int x,
      final int y,
      final int z,
      final AuditCell cell,
      final int flight) {
    final String up = cell.property("facing");
    final int hx = x + Compass.dx(up);
    final int hz = z + Compass.dz(up);
    final int lx = x - Compass.dx(up);
    final int lz = z - Compass.dz(up);
    final double high = surfaceFacing(open, hx, y, hz, up);
    final double low = surfaceFacing(open, lx, y, lz, Compass.opposite(up));
    final double top = y + 1.0;
    final double bottom = y + 0.5;
    if (high == NO_FLOOR || high < top - 1.0) {
      if (flight > 1) {
        site.report(
            AuditRule.STAIR_DEAD_END, x, y, z, "the top of this stair has nothing to walk onto");
      }
    } else if (high - top > WALK_RISE && !isWallAhead(open, hx, y, hz)) {
      site.report(
          AuditRule.STAIR_RISE,
          x,
          y,
          z,
          "the next step up rises " + (high - top) + " blocks, more than a walk step");
    } else if (flight > 1 && high - top > WALK_RISE && !hasSideExit(open, x, y, z, up)) {
      site.report(AuditRule.STAIR_DEAD_END, x, y, z, "this stair runs into a wall");
    }
    if (low != NO_FLOOR && bottom - low > WALK_RISE && flight > 1) {
      site.report(
          AuditRule.STAIR_RISE,
          x,
          y,
          z,
          "the bottom of this stair stands " + (bottom - low) + " blocks over the floor");
    }
    if (low != NO_FLOOR && low - bottom > WALK_RISE && flight == 1 && high - top > WALK_RISE) {
      site.report(AuditRule.STAIR_RISE, x, y, z, "this step is sunk in the floor");
    }
    if (flight > 1) {
      headroom(site, open, x, y, z);
    }
  }

  private static boolean hasSideExit(
      final AuditGrid open, final int x, final int y, final int z, final String up) {
    for (final int turn : new int[] {1, -1}) {
      final String side = Compass.turned(up, turn);
      int across = 1;
      while (isTread(open.at(x + Compass.dx(side) * across, y, z + Compass.dz(side) * across))) {
        across++;
      }
      final int sx = x + Compass.dx(side) * across;
      final int sz = z + Compass.dz(side) * across;
      final double floor = surfaceFacing(open, sx, y, sz, side);
      if (!open.at(sx, y + 1, sz).hasBody()
          && !open.at(sx, y + 2, sz).hasBody()
          && Math.abs(floor - (y + 1.0)) <= WALK_RISE) {
        return true;
      }
    }
    return false;
  }

  private static boolean isWallAhead(final AuditGrid open, final int x, final int y, final int z) {
    return open.at(x, y + 1, z).shape().isFull() && open.at(x, y + 2, z).shape().isFull();
  }

  private static void headroom(
      final AuditSite site, final AuditGrid open, final int x, final int y, final int z) {
    for (int up = 1; up <= HEADROOM; up++) {
      if (open.at(x, y + up, z).hasBody()) {
        site.report(AuditRule.STAIR_HEADROOM, x, y, z, "this step has no two blocks of headroom");
        return;
      }
    }
  }
}
