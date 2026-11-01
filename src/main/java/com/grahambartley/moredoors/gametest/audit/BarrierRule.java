package com.grahambartley.moredoors.gametest.audit;

import com.grahambartley.moredoors.vault.site.VaultExits;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

final class BarrierRule {

  private static final String[] SIDES = {"north", "east"};
  private static final int DROP = 2;
  private static final int FLOOR_SEARCH = 4;

  private BarrierRule() {}

  static void check(final AuditSite site) {
    gates(site);
    fences(site);
  }

  private static void gates(final AuditSite site) {
    final List<AuditFixture> barriers = new ArrayList<>();
    Stream.of(VaultFixture.SHUTTER, VaultFixture.CAGE)
        .flatMap(kind -> site.fixtures(kind).stream())
        .filter(fixture -> !SiteScenes.keptClear(site, fixture.x(), fixture.y(), fixture.z()))
        .forEach(barriers::add);
    if (barriers.isEmpty()) {
      return;
    }
    final AuditGrid cut = cutOffWaysOut(site);
    final Walker walker = new Walker(cut, Body.PLAYER, Stride.ESCAPE);
    final Set<AuditFixture> seen = new HashSet<>();
    for (final AuditFixture barrier : barriers) {
      if (seen.add(barrier)) {
        final List<AuditFixture> group = groupOf(barrier, barriers);
        seen.addAll(group);
        bypass(site, cut, walker, group);
      }
    }
  }

  private static AuditGrid cutOffWaysOut(final AuditSite site) {
    final AuditGrid cut = SiteScenes.alarmWithSealedDoorsShut(site);
    Stream.of(VaultFixture.WAY_OUT, VaultFixture.ENTRANCE)
        .flatMap(kind -> site.fixtures(kind).stream())
        .forEach(anchor -> wallAround(cut, anchor));
    for (int x = cut.minX(); x <= cut.maxX(); x++) {
      for (int z = cut.minZ(); z <= cut.maxZ(); z++) {
        for (int y = cut.minY(); y <= cut.maxY(); y++) {
          if (!site.inPiece(x, y, z)) {
            cut.put(x, y, z, AuditCell.WALL);
          }
        }
      }
    }
    return cut;
  }

  private static void wallAround(final AuditGrid grid, final AuditFixture anchor) {
    for (int dx = -VaultExits.CLEAR_ACROSS; dx <= VaultExits.CLEAR_ACROSS; dx++) {
      for (int dz = -VaultExits.CLEAR_ACROSS; dz <= VaultExits.CLEAR_ACROSS; dz++) {
        for (int dy = -VaultExits.CLEAR_BELOW; dy <= VaultExits.CLEAR_ABOVE; dy++) {
          if (!grid.at(anchor.x() + dx, anchor.y() + dy, anchor.z() + dz).hasBody()) {
            grid.put(anchor.x() + dx, anchor.y() + dy, anchor.z() + dz, AuditCell.WALL);
          }
        }
      }
    }
  }

  private static List<AuditFixture> groupOf(
      final AuditFixture start, final List<AuditFixture> barriers) {
    final List<AuditFixture> group = new ArrayList<>();
    final Deque<AuditFixture> queue = new ArrayDeque<>(List.of(start));
    final Set<AuditFixture> seen = new HashSet<>(List.of(start));
    while (!queue.isEmpty()) {
      final AuditFixture next = queue.poll();
      group.add(next);
      for (final AuditFixture other : barriers) {
        if (Math.abs(other.x() - next.x())
                    + Math.abs(other.y() - next.y())
                    + Math.abs(other.z() - next.z())
                == 1
            && seen.add(other)) {
          queue.add(other);
        }
      }
    }
    return group;
  }

  private static void bypass(
      final AuditSite site,
      final AuditGrid cut,
      final Walker walker,
      final List<AuditFixture> group) {
    final Set<Long> own = new HashSet<>();
    group.forEach(barrier -> own.add(WalkMap.key(barrier.x(), barrier.y(), barrier.z())));
    for (final AuditFixture barrier : group) {
      for (final String side : SIDES) {
        final int dx = Compass.dx(side);
        final int dz = Compass.dz(side);
        final int[] one = {barrier.x() + dx, barrier.y(), barrier.z() + dz};
        final int[] two = {barrier.x() - dx, barrier.y(), barrier.z() - dz};
        if (!own.contains(WalkMap.key(one[0], one[1], one[2]))
            && !own.contains(WalkMap.key(two[0], two[1], two[2]))
            && walker.canStandAt(one[0], one[1], one[2])
            && walker.canStandAt(two[0], two[1], two[2])) {
          if (walker.reachesAny(one, column(two))) {
            site.report(
                AuditRule.BARRIER_BYPASS,
                barrier.x(),
                barrier.y(),
                barrier.z(),
                "shut, this "
                    + barrier.kind().asString()
                    + " can still be walked around, from "
                    + one[0]
                    + ","
                    + one[1]
                    + ","
                    + one[2]
                    + " to "
                    + two[0]
                    + ","
                    + two[1]
                    + ","
                    + two[2]);
            return;
          }
        }
      }
    }
  }

  private static List<int[]> column(final int[] cell) {
    return List.of(
        new int[] {cell[0], cell[1] - 1, cell[2]}, cell, new int[] {cell[0], cell[1] + 1, cell[2]});
  }

  private static boolean isBarrier(final AuditCell cell) {
    return cell.named("_fence") || cell.named("_wall") || cell.is("minecraft:iron_bars");
  }

  private static void fences(final AuditSite site) {
    final AuditGrid shut = SiteScenes.doorsShut(site);
    final Walker walker = new Walker(shut, Body.PLAYER, Stride.ESCAPE);
    final Set<Long> seen = new HashSet<>();
    shut.forEachCell(
        (x, y, z, cell) -> {
          if (isBarrier(cell)) {
            if (!shut.at(x, y - 1, z).hasBody() && !shut.at(x, y + 1, z).hasBody()) {
              site.report(
                  AuditRule.BARRIER_UNSUPPORTED, x, y, z, cell.block() + " stands on nothing");
            }
            if (!seen.contains(WalkMap.key(x, y, z))) {
              final List<int[]> run = run(shut, x, y, z);
              run.forEach(part -> seen.add(WalkMap.key(part[0], part[1], part[2])));
              reason(site, shut, walker, run, cell);
            }
          }
        });
  }

  private static List<int[]> run(final AuditGrid grid, final int x, final int y, final int z) {
    final List<int[]> found = new ArrayList<>();
    final Set<Long> seen = new HashSet<>(List.of(WalkMap.key(x, y, z)));
    final Deque<int[]> queue = new ArrayDeque<>();
    queue.add(new int[] {x, y, z});
    while (!queue.isEmpty()) {
      final int[] next = queue.poll();
      found.add(next);
      for (final int[] step :
          new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
        final int[] near = {next[0] + step[0], next[1] + step[1], next[2] + step[2]};
        if (isBarrier(grid.at(near[0], near[1], near[2]))
            && seen.add(WalkMap.key(near[0], near[1], near[2]))) {
          queue.add(near);
        }
      }
    }
    return found;
  }

  private static boolean isWalkedBeside(final AuditSite site, final List<int[]> run) {
    return run.stream()
        .anyMatch(
            part ->
                site.waysWalked().stream()
                    .anyMatch(map -> map.reachesNear(part[0], part[1], part[2], 1, 1, 1)));
  }

  private static void reason(
      final AuditSite site,
      final AuditGrid shut,
      final Walker walker,
      final List<int[]> run,
      final AuditCell cell) {
    if (!isWalkedBeside(site, run)
        || run.stream().anyMatch(part -> hasPlainReason(shut, part[0], part[1], part[2]))) {
      return;
    }
    final int[] first = run.getFirst();
    for (final int[] part : run) {
      for (final String side : SIDES) {
        final int dx = Compass.dx(side);
        final int dz = Compass.dz(side);
        if (walker.canStandAt(part[0] + dx, part[1], part[2] + dz)
            && walker.canStandAt(part[0] - dx, part[1], part[2] - dz)) {
          final int[] one = {part[0] + dx, part[1], part[2] + dz};
          final int[] two = {part[0] - dx, part[1], part[2] - dz};
          if (!walker.reachesAny(one, column(two))) {
            return;
          }
        }
      }
    }
    site.report(
        AuditRule.BARRIER_NO_REASON,
        first[0],
        first[1],
        first[2],
        cell.block() + " guards no drop, pen, window or counter");
  }

  private static boolean hasPlainReason(
      final AuditGrid grid, final int x, final int y, final int z) {
    for (final String side : SIDES) {
      final int dx = Compass.dx(side);
      final int dz = Compass.dz(side);
      final boolean oneOpen = !grid.at(x + dx, y, z + dz).hasBody();
      final boolean twoOpen = !grid.at(x - dx, y, z - dz).hasBody();
      if (oneOpen && twoOpen) {
        final int one = floorBelow(grid, x + dx, y, z + dz);
        final int two = floorBelow(grid, x - dx, y, z - dz);
        final int base = floorBelow(grid, x, y, z);
        if (Math.abs(one - two) >= DROP
            || one < y - 1
            || two < y - 1
            || base > Math.min(one, two)) {
          return true;
        }
      }
      if (grid.at(x + dx, y, z + dz).shape().isFull()
          && grid.at(x - dx, y, z - dz).shape().isFull()) {
        return true;
      }
    }
    return false;
  }

  private static int floorBelow(final AuditGrid grid, final int x, final int y, final int z) {
    for (int level = y - 1; level >= y - FLOOR_SEARCH; level--) {
      if (grid.at(x, level, z).hasBody()) {
        return level;
      }
    }
    return y - FLOOR_SEARCH - 1;
  }
}
