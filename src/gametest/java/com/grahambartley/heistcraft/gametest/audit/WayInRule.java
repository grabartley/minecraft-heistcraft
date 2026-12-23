package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final class WayInRule {

  private static final int SEEN_WITHIN = VaultWay.REACH - 1;
  private static final int ROOF_REACH = 3;
  private static final double EYE_HEIGHT = 1.62;
  private static final int SIGHT_STEPS = 64;
  private static final AuditCell SEEN =
      new AuditCell("audit:seen", Map.of(), BlockShape.EMPTY, AuditCell.Trait.HAZARD);

  private WayInRule() {}

  static void check(final AuditSite site) {
    final List<AuditFixture> boxes = new ArrayList<>(site.fixtures(VaultFixture.DEPOSIT_BOX));
    boxes.addAll(site.fixtures(VaultFixture.LOCKER));
    boxes.addAll(site.fixtures(VaultFixture.CREW_BOX));
    if (site.waysIn().isEmpty() || boxes.isEmpty()) {
      return;
    }
    everyBoxIsPastAMarker(site, boxes);
    Arrays.stream(VaultWay.values())
        .filter(way -> way != VaultWay.MAIN && !markers(site, way).isEmpty())
        .forEach(way -> canComeInBy(site, way));
  }

  private static void everyBoxIsPastAMarker(final AuditSite site, final List<AuditFixture> boxes) {
    final List<WalkMap> unseen = walksEndingAt(site, Arrays.asList(VaultWay.values()));
    for (final AuditFixture box : boxes) {
      if (unseen.stream().anyMatch(map -> Near.around(box, 1).reachedBy(map))) {
        site.report(
            AuditRule.WAY_IN,
            box.x(),
            box.y(),
            box.z(),
            "a walk from outside reaches this box without passing any way in marker");
      }
    }
  }

  private static void canComeInBy(final AuditSite site, final VaultWay way) {
    final List<WalkMap> walks =
        walksEndingAt(
            site, Arrays.stream(VaultWay.values()).filter(other -> other != way).toList());
    for (final AuditFixture marker : markers(site, way)) {
      if (walks.stream().noneMatch(map -> Near.around(marker, 1).reachedBy(map))) {
        site.report(
            AuditRule.WAY_IN,
            marker.x(),
            marker.y(),
            marker.z(),
            "no walk from outside reaches this way in before passing another");
      }
    }
  }

  private static List<WalkMap> walksEndingAt(final AuditSite site, final List<VaultWay> ways) {
    final AuditGrid open = site.openScene().with(grid -> openRoofHatches(site, grid));
    final AuditGrid watched =
        open.with(
            grid ->
                ways.stream()
                    .flatMap(way -> markers(site, way).stream())
                    .forEach(marker -> endWhereSeen(site, open, grid, marker)));
    final Walker walker = new Walker(watched, Body.PLAYER, Stride.WALK);
    return Stream.concat(
            site.waysIn().stream(),
            markers(site, VaultWay.ROOF_HATCH).stream().map(marker -> roofOver(open, marker)))
        .map(walker::from)
        .toList();
  }

  private static void openRoofHatches(final AuditSite site, final AuditGrid grid) {
    for (final AuditFixture marker : markers(site, VaultWay.ROOF_HATCH)) {
      for (final int[] cell : roofOver(grid, marker)) {
        final AuditCell hatch = grid.at(cell[0], cell[1], cell[2]);
        if (hatch.named("_trapdoor") && grid.at(cell[0], cell[1] - 1, cell[2]).climbable()) {
          final Map<String, String> lifted = new HashMap<>(hatch.properties());
          lifted.put("open", "true");
          grid.put(cell[0], cell[1], cell[2], site.cells().cell(hatch.block(), lifted));
        }
      }
    }
  }

  private static List<int[]> roofOver(final AuditGrid grid, final AuditFixture marker) {
    final List<int[]> roof = new ArrayList<>();
    for (int x = marker.x() - ROOF_REACH; x <= marker.x() + ROOF_REACH; x++) {
      for (int z = marker.z() - ROOF_REACH; z <= marker.z() + ROOF_REACH; z++) {
        int y = grid.maxY();
        while (y > marker.y() && !grid.at(x, y, z).hasBody()) {
          y--;
        }
        if (y > marker.y()) {
          roof.add(new int[] {x, y, z});
          roof.add(new int[] {x, y + 1, z});
        }
      }
    }
    return roof;
  }

  private static List<AuditFixture> markers(final AuditSite site, final VaultWay way) {
    final List<AuditFixture> markers = new ArrayList<>(site.fixtures(way.marker()));
    if (way == VaultWay.MAIN) {
      markers.addAll(site.fixtures(VaultFixture.ENTRANCE));
    }
    return markers;
  }

  private static void endWhereSeen(
      final AuditSite site, final AuditGrid open, final AuditGrid grid, final AuditFixture marker) {
    for (int dx = -SEEN_WITHIN; dx <= SEEN_WITHIN; dx++) {
      for (int dz = -SEEN_WITHIN; dz <= SEEN_WITHIN; dz++) {
        for (int dy = -SEEN_WITHIN; dy <= SEEN_WITHIN; dy++) {
          final int x = marker.x() + dx;
          final int y = marker.y() + dy;
          final int z = marker.z() + dz;
          if (dx * dx + dy * dy + dz * dz <= SEEN_WITHIN * SEEN_WITHIN
              && site.inPiece(x, y, z)
              && sees(open, x, y, z, marker)) {
            grid.put(x, y, z, SEEN);
          }
        }
      }
    }
  }

  private static boolean sees(
      final AuditGrid grid, final int x, final int y, final int z, final AuditFixture marker) {
    for (int step = 0; step <= SIGHT_STEPS; step++) {
      final double along = (double) step / SIGHT_STEPS;
      if (solidAt(
          grid,
          x + 0.5 + (marker.x() - x) * along,
          y + EYE_HEIGHT + (marker.y() + VaultWay.SIGHT_HEIGHT - y - EYE_HEIGHT) * along,
          z + 0.5 + (marker.z() - z) * along)) {
        return false;
      }
    }
    return true;
  }

  private static boolean solidAt(
      final AuditGrid grid, final double x, final double y, final double z) {
    final int cx = (int) Math.floor(x);
    final int cy = (int) Math.floor(y);
    final int cz = (int) Math.floor(z);
    final BlockShape shape = grid.at(cx, cy, cz).shape();
    final double inX = (x - cx) * BlockShape.UNIT;
    final double inY = (y - cy) * BlockShape.UNIT;
    final double inZ = (z - cz) * BlockShape.UNIT;
    return IntStream.range(0, shape.boxes())
        .anyMatch(
            box ->
                inX >= shape.minX(box)
                    && inX <= shape.maxX(box)
                    && inY >= shape.minY(box)
                    && inY <= shape.maxY(box)
                    && inZ >= shape.minZ(box)
                    && inZ <= shape.maxZ(box));
  }
}
