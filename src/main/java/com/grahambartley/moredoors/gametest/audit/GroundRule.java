package com.grahambartley.moredoors.gametest.audit;

public final class GroundRule {

  private static final int FLOOR_SEARCH = 4;

  private GroundRule() {}

  public static void check(final AuditSite site) {
    final AuditGrid grid = site.grid();
    grid.forEachCell(
        (x, y, z, cell) -> {
          if (cell.named("_door") && "lower".equals(cell.property("half"))) {
            final String facing = cell.property("facing");
            side(site, x, y, z, facing);
            side(site, x, y, z, Compass.opposite(facing));
          }
          if (cell.named("_pane") && !site.isTerrain(x, y, z)) {
            window(site, x, y, z);
          }
        });
  }

  private static void side(
      final AuditSite site, final int x, final int y, final int z, final String side) {
    final AuditGrid grid = site.grid();
    final int sx = x + Compass.dx(side);
    final int sz = z + Compass.dz(side);
    if (site.isTerrain(sx, y, sz) && grid.at(sx, y, sz).hasBody()) {
      site.report(
          AuditRule.SITE_BURIED_DOOR, x, y, z, "terrain fills the " + side + " of this door");
      return;
    }
    if (!hasFloor(grid, sx, y, sz)) {
      site.report(AuditRule.SITE_DOOR_IN_AIR, x, y, z, "nothing to stand on to the " + side);
    }
  }

  private static boolean hasFloor(final AuditGrid grid, final int x, final int y, final int z) {
    for (int level = y; level >= y - FLOOR_SEARCH; level--) {
      final AuditCell cell = grid.at(x, level, z);
      if (cell.hasBody() || cell.water()) {
        return true;
      }
    }
    return false;
  }

  private static void window(final AuditSite site, final int x, final int y, final int z) {
    final AuditGrid grid = site.grid();
    for (final String side : new String[] {"north", "east", "south", "west"}) {
      final int sx = x + Compass.dx(side);
      final int sz = z + Compass.dz(side);
      if (site.isTerrain(sx, y, sz) && grid.at(sx, y, sz).shape().isFull()) {
        site.report(AuditRule.SITE_TERRAIN_WALL, x, y, z, "terrain stands against this window");
        return;
      }
    }
  }
}
