package com.grahambartley.heistcraft.gametest.audit;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

final class EnclosureRule {

  private static final String SHELL = "heistcraft:reinforced_";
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
    final LongOpenHashSet outside = skyAbove(grid, ground);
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

  private static LongOpenHashSet skyAbove(final AuditGrid grid, final int ground) {
    final LongOpenHashSet open = new LongOpenHashSet();
    for (int x = grid.minX(); x <= grid.maxX(); x++) {
      for (int z = grid.minZ(); z <= grid.maxZ(); z++) {
        for (int y = grid.maxY(); y > ground && !grid.at(x, y, z).hasBody(); y--) {
          open.add(WalkMap.key(x, y, z));
        }
      }
    }
    return open;
  }
}
