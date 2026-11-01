package com.grahambartley.moredoors.gametest.audit;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

final class SupportRule {

  private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

  private SupportRule() {}

  private static boolean holds(final AuditCell cell) {
    return !cell.isAir() && !cell.water() && !cell.hazard();
  }

  static void check(final AuditSite site) {
    final AuditGrid grid = site.grid();
    final LongOpenHashSet seen = new LongOpenHashSet();
    final List<List<int[]>> parts = new ArrayList<>();
    grid.forEachCell(
        (x, y, z, cell) -> {
          if (holds(cell) && !seen.contains(WalkMap.key(x, y, z))) {
            parts.add(part(grid, x, y, z, seen));
          }
        });
    final List<int[]> largest = largestOf(parts);
    for (final List<int[]> part : parts) {
      if (part != largest && !standsOnWhatIsBelowIt(site, part)) {
        final int[] lowest = lowest(part);
        site.report(
            AuditRule.FLOATING,
            lowest[0],
            lowest[1],
            lowest[2],
            part.size() + " blocks touch nothing that stands");
      }
    }
    overhangs(site, grid);
  }

  private static int[] lowest(final List<int[]> part) {
    int[] best = part.getFirst();
    for (final int[] cell : part) {
      if (cell[1] < best[1]
          || (cell[1] == best[1]
              && (cell[0] < best[0] || (cell[0] == best[0] && cell[2] < best[2])))) {
        best = cell;
      }
    }
    return best;
  }

  private static boolean standsOnWhatIsBelowIt(final AuditSite site, final List<int[]> part) {
    return site.groundY().isEmpty()
        && part.stream()
            .anyMatch(
                cell ->
                    site.pieces().stream()
                        .anyMatch(
                            piece ->
                                piece.contains(cell[0], cell[1], cell[2])
                                    && cell[1] == piece.originY()));
  }

  private static List<int[]> largestOf(final List<List<int[]>> parts) {
    List<int[]> largest = parts.getFirst();
    for (final List<int[]> part : parts) {
      if (part.size() > largest.size()) {
        largest = part;
      }
    }
    return largest;
  }

  private static List<int[]> part(
      final AuditGrid grid, final int x, final int y, final int z, final LongOpenHashSet seen) {
    final List<int[]> found = new ArrayList<>();
    final Deque<int[]> queue = new ArrayDeque<>();
    queue.add(new int[] {x, y, z});
    seen.add(WalkMap.key(x, y, z));
    while (!queue.isEmpty()) {
      final int[] next = queue.poll();
      found.add(next);
      for (int dx = -1; dx <= 1; dx++) {
        for (int dy = -1; dy <= 1; dy++) {
          for (int dz = -1; dz <= 1; dz++) {
            final int nx = next[0] + dx;
            final int ny = next[1] + dy;
            final int nz = next[2] + dz;
            if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) <= 2
                && holds(grid.at(nx, ny, nz))
                && seen.add(WalkMap.key(nx, ny, nz))) {
              queue.add(new int[] {nx, ny, nz});
            }
          }
        }
      }
    }
    return found;
  }

  private static void overhangs(final AuditSite site, final AuditGrid grid) {
    grid.forEachCell(
        (x, y, z, cell) -> {
          if (cell.hasBody()
              && site.inPiece(x, y, z)
              && (cell.shape().isFull() || cell.named("_slab"))
              && !holds(grid.at(x, y - 1, z))
              && !holds(grid.at(x, y + 1, z))
              && sideTouches(grid, x, y, z) == 1) {
            site.report(
                AuditRule.OVERHANG, x, y, z, cell.block() + " sticks out with nothing under it");
          }
        });
  }

  private static int sideTouches(final AuditGrid grid, final int x, final int y, final int z) {
    int touching = 0;
    for (final int[] side : SIDES) {
      if (holds(grid.at(x + side[0], y, z + side[1]))) {
        touching++;
      }
    }
    return touching;
  }
}
