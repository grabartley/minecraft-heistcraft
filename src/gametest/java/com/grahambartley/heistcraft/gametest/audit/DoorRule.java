package com.grahambartley.heistcraft.gametest.audit;

import java.util.ArrayList;
import java.util.List;

final class DoorRule {

  private DoorRule() {}

  private record Hung(int x, int y, int z, String facing, AuditCell cell) {}

  static void check(final AuditSite site) {
    final AuditGrid shut = SiteScenes.doorsShut(site);
    final Walker shutWalker = new Walker(shut, Body.PLAYER, Stride.ESCAPE);
    final Walker openWalker = new Walker(SiteScenes.open(site), Body.PLAYER, Stride.WALK);
    final List<WalkMap> spaces = new ArrayList<>();
    for (final Hung door : hungDoors(shut)) {
      gaps(site, shut, door);
      hole(site, shut, door);
      sides(site, shut, shutWalker, openWalker, door, spaces);
    }
    site.sealed().forEach(opening -> sealed(site, shut, openWalker, opening));
  }

  private static List<Hung> hungDoors(final AuditGrid grid) {
    final List<Hung> doors = new ArrayList<>();
    grid.forEachCell(
        (x, y, z, cell) -> {
          if (cell.named("_door") && "lower".equals(cell.property("half"))) {
            doors.add(new Hung(x, y, z, cell.property("facing"), cell));
          }
        });
    return doors;
  }

  private static boolean isClosedOff(final AuditCell cell) {
    return cell.hasBody() || cell.is("heistcraft:side_door_seed");
  }

  private static void gaps(final AuditSite site, final AuditGrid grid, final Hung door) {
    for (final int turn : new int[] {1, -1}) {
      final String side = Compass.turned(door.facing(), turn);
      final int x = door.x() + Compass.dx(side);
      final int z = door.z() + Compass.dz(side);
      for (int rise = 0; rise < 2; rise++) {
        if (!isClosedOff(grid.at(x, door.y() + rise, z))) {
          site.report(AuditRule.DOOR_GAP, x, door.y() + rise, z, "an open cell beside a door leaf");
        }
      }
    }
  }

  private static void hole(final AuditSite site, final AuditGrid grid, final Hung door) {
    if (!isClosedOff(grid.at(door.x(), door.y() + 2, door.z()))) {
      site.report(
          AuditRule.DOOR_HOLE, door.x(), door.y() + 2, door.z(), "an open cell over a door leaf");
    }
  }

  private static void sides(
      final AuditSite site,
      final AuditGrid shut,
      final Walker shutWalker,
      final Walker openWalker,
      final Hung door,
      final List<WalkMap> spaces) {
    final int fx = door.x() + Compass.dx(door.facing());
    final int fz = door.z() + Compass.dz(door.facing());
    final int bx = door.x() - Compass.dx(door.facing());
    final int bz = door.z() - Compass.dz(door.facing());
    final boolean front = openWalker.canStandAt(fx, door.y(), fz);
    final boolean back = openWalker.canStandAt(bx, door.y(), bz);
    if (!front || !back) {
      site.report(
          AuditRule.DOOR_INTO_WALL,
          door.x(),
          door.y(),
          door.z(),
          "no place to stand on the " + (front ? "back" : "front") + " of this door");
      return;
    }
    final WalkMap space = spaceOf(shutWalker, fx, door.y(), fz, spaces);
    if (space.reachesNear(bx, door.y(), bz, 0, 1, 1)) {
      site.report(
          AuditRule.DOOR_SAME_SPACE,
          door.x(),
          door.y(),
          door.z(),
          "with every door shut both sides of this door are still one space");
    }
  }

  private static WalkMap spaceOf(
      final Walker walker, final int x, final int y, final int z, final List<WalkMap> spaces) {
    for (final WalkMap known : spaces) {
      if (known.reachesNear(x, y, z, 0, 0, 0)) {
        return known;
      }
    }
    final WalkMap space = walker.from(x, y, z);
    spaces.add(space);
    return space;
  }

  private static void sealed(
      final AuditSite site,
      final AuditGrid shut,
      final Walker openWalker,
      final SealedOpening opening) {
    for (final int[] cell : opening.swingCells()) {
      if (shut.at(cell[0], cell[1], cell[2]).hasBody()) {
        site.report(
            AuditRule.DOOR_INTO_WALL,
            cell[0],
            cell[1],
            cell[2],
            "a sealed door swings into this cell");
      }
    }
    final String out = opening.facing();
    final int fx = opening.x() + Compass.dx(out);
    final int fz = opening.z() + Compass.dz(out);
    final int bx = opening.x() - Compass.dx(out);
    final int bz = opening.z() - Compass.dz(out);
    if (!openWalker.canStandAt(fx, opening.y(), fz)
        || !openWalker.canStandAt(bx, opening.y(), bz)) {
      site.report(
          AuditRule.DOOR_INTO_WALL,
          opening.x(),
          opening.y(),
          opening.z(),
          "a sealed door needs somewhere to stand on both sides");
    }
  }
}
