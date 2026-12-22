package com.grahambartley.heistcraft.gametest.audit;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

public final class SiteRing {

  private SiteRing() {}

  public static List<int[]> around(final AuditGrid grid, final OptionalInt roof) {
    final List<int[]> found = new ArrayList<>();
    for (int x = grid.minX(); x <= grid.maxX(); x++) {
      standOn(grid, x, grid.minZ(), roof, found);
      standOn(grid, x, grid.maxZ(), roof, found);
    }
    for (int z = grid.minZ(); z <= grid.maxZ(); z++) {
      standOn(grid, grid.minX(), z, roof, found);
      standOn(grid, grid.maxX(), z, roof, found);
    }
    return found;
  }

  private static int firstOpen(
      final AuditGrid grid, final int x, final int z, final OptionalInt roof) {
    if (roof.isEmpty()) {
      return grid.maxY();
    }
    int y = Math.min(grid.maxY(), roof.getAsInt());
    while (y > grid.minY() && grid.at(x, y, z).hasBody()) {
      y--;
    }
    return y;
  }

  private static void standOn(
      final AuditGrid grid,
      final int x,
      final int z,
      final OptionalInt roof,
      final List<int[]> found) {
    for (int y = firstOpen(grid, x, z, roof); y > grid.minY(); y--) {
      final AuditCell cell = grid.at(x, y, z);
      if (cell.hazard()) {
        return;
      }
      if (cell.hasBody()) {
        found.add(new int[] {x, y + 1, z});
        return;
      }
    }
  }
}
