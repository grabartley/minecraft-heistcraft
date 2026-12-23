package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.ArrayList;
import java.util.List;

final class WayOutRule {

  private static final int HAND_ACROSS = 2;

  private WayOutRule() {}

  static void check(final AuditSite site) {
    final AuditGrid alarm = SiteScenes.alarm(site);
    final Walker walker = new Walker(alarm, Body.PLAYER, Stride.WALK);
    final List<int[]> outside = outsideCells(site);
    if (outside.isEmpty()) {
      return;
    }
    final List<int[]> getsOut = new ArrayList<>();
    final List<AuditFixture> boxes = new ArrayList<>(site.fixtures(VaultFixture.DEPOSIT_BOX));
    boxes.addAll(site.fixtures(VaultFixture.LOCKER));
    boxes.addAll(site.fixtures(VaultFixture.CREW_BOX));
    for (final AuditFixture box : boxes) {
      final List<int[]> stands = standsBeside(alarm, walker, box);
      if (stands.stream().anyMatch(stand -> knownWayOut(walker, getsOut, stand))) {
        continue;
      }
      final int[] out =
          stands.stream()
              .filter(stand -> walker.reachesAny(stand, outside))
              .findFirst()
              .orElse(null);
      if (out != null) {
        getsOut.add(out);
      } else if (!stands.isEmpty()) {
        site.report(
            AuditRule.WAY_OUT,
            box.x(),
            box.y(),
            box.z(),
            "with shutters and cages shut there is no walk from this box to outside");
      }
    }
  }

  private static boolean knownWayOut(
      final Walker walker, final List<int[]> getsOut, final int[] stand) {
    return getsOut.stream().anyMatch(known -> walker.sameSpace(stand, known));
  }

  private static List<int[]> outsideCells(final AuditSite site) {
    final List<int[]> cells = new ArrayList<>();
    site.waysIn().forEach(cells::addAll);
    return cells;
  }

  private static List<int[]> standsBeside(
      final AuditGrid grid, final Walker walker, final AuditFixture box) {
    final List<int[]> stands = new ArrayList<>();
    for (int dx = -HAND_ACROSS; dx <= HAND_ACROSS; dx++) {
      for (int dz = -HAND_ACROSS; dz <= HAND_ACROSS; dz++) {
        if ((dx != 0 || dz != 0)
            && walker.canStandAt(box.x() + dx, box.y(), box.z() + dz)
            && handFits(grid, box, dx, dz)) {
          stands.add(new int[] {box.x() + dx, box.y(), box.z() + dz});
        }
      }
    }
    return stands;
  }

  private static boolean handFits(
      final AuditGrid grid, final AuditFixture box, final int dx, final int dz) {
    return clear(grid, box, dx, dz, true) || clear(grid, box, dx, dz, false);
  }

  private static boolean clear(
      final AuditGrid grid,
      final AuditFixture box,
      final int dx,
      final int dz,
      final boolean acrossFirst) {
    int x = box.x();
    int z = box.z();
    final int endX = box.x() + dx;
    final int endZ = box.z() + dz;
    while (true) {
      final boolean moveX = x != endX && (acrossFirst || z == endZ);
      x += moveX ? Integer.signum(endX - x) : 0;
      z += moveX ? 0 : Integer.signum(endZ - z);
      if (x == endX && z == endZ) {
        return true;
      }
      if (grid.at(x, box.y(), z).hasBody() && grid.at(x, box.y() + 1, z).hasBody()) {
        return false;
      }
    }
  }
}
