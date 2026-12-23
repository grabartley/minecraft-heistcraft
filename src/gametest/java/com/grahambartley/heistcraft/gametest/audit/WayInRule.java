package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final class WayInRule {

  private static final int SEEN_WITHIN = VaultWay.REACH - 1;
  private static final double EYE_HEIGHT = 1.62;
  private static final int SIGHT_STEPS = 64;
  private static final AuditCell SEEN =
      new AuditCell("audit:seen", Map.of(), BlockShape.EMPTY, AuditCell.Trait.HAZARD);

  private WayInRule() {}

  static void check(final AuditSite site) {
    if (site.waysIn().isEmpty() || site.fixtures(VaultFixture.ENTRANCE).isEmpty()) {
      return;
    }
    final AuditGrid watched = site.openScene().with(grid -> endAtMarkers(site, grid));
    final Walker walker = new Walker(watched, Body.PLAYER, Stride.WALK);
    final List<WalkMap> unseen = site.waysIn().stream().map(walker::from).toList();
    final List<AuditFixture> boxes = new ArrayList<>(site.fixtures(VaultFixture.DEPOSIT_BOX));
    boxes.addAll(site.fixtures(VaultFixture.LOCKER));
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

  private static void endAtMarkers(final AuditSite site, final AuditGrid grid) {
    final AuditGrid open = site.openScene();
    Stream.concat(
            Stream.of(VaultFixture.ENTRANCE),
            Arrays.stream(VaultWay.values()).map(VaultWay::marker))
        .flatMap(kind -> site.fixtures(kind).stream())
        .forEach(marker -> endWhereSeen(site, open, grid, marker));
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
