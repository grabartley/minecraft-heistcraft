package com.grahambartley.moredoors.gametest.audit;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.Deque;

final class EnclosureRule {

  private static final String SHELL = "more-doors:reinforced_";
  private static final int[][] FACES = {
    {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
  };

  private EnclosureRule() {}

  static void check(final AuditSite site) {
    if (site.groundY().isEmpty() || site.buried()) {
      return;
    }
    final int ground = site.groundY().getAsInt();
    final AuditGrid grid = site.grid();
    final LongOpenHashSet outside = outdoorAir(grid, ground);
    grid.forEachCell(
        (x, y, z, cell) -> {
          if (y > ground && isHidden(site, x, y, z, cell) && touches(outside, x, y, z)) {
            site.report(AuditRule.ENCLOSURE, x, y, z, cell.block() + " shows above ground");
          }
        });
  }

  private static boolean isHidden(
      final AuditSite site, final int x, final int y, final int z, final AuditCell cell) {
    return cell.block().startsWith(SHELL) || isJacket(site, x, y, z, cell);
  }

  private static boolean isJacket(
      final AuditSite site, final int x, final int y, final int z, final AuditCell cell) {
    if (!cell.hasBody()) {
      return false;
    }
    return site.pieces().stream()
        .filter(piece -> piece.template().isVaultRoom() && piece.contains(x, y, z))
        .anyMatch(
            piece ->
                x == piece.originX()
                    || x == piece.maxX()
                    || y == piece.originY()
                    || y == piece.maxY()
                    || z == piece.originZ()
                    || z == piece.maxZ());
  }

  private static boolean touches(
      final LongOpenHashSet outside, final int x, final int y, final int z) {
    for (final int[] face : FACES) {
      if (outside.contains(WalkMap.key(x + face[0], y + face[1], z + face[2]))) {
        return true;
      }
    }
    return false;
  }

  private static LongOpenHashSet outdoorAir(final AuditGrid grid, final int ground) {
    final LongOpenHashSet seen = new LongOpenHashSet();
    final Deque<int[]> queue = new ArrayDeque<>();
    for (int x = grid.minX(); x <= grid.maxX(); x++) {
      for (int z = grid.minZ(); z <= grid.maxZ(); z++) {
        queue.add(new int[] {x, grid.maxY(), z});
        seen.add(WalkMap.key(x, grid.maxY(), z));
      }
    }
    while (!queue.isEmpty()) {
      final int[] next = queue.poll();
      for (final int[] face : FACES) {
        final int nx = next[0] + face[0];
        final int ny = next[1] + face[1];
        final int nz = next[2] + face[2];
        if (ny > ground
            && grid.contains(nx, ny, nz)
            && !grid.at(nx, ny, nz).hasBody()
            && seen.add(WalkMap.key(nx, ny, nz))) {
          queue.add(new int[] {nx, ny, nz});
        }
      }
    }
    return seen;
  }
}
