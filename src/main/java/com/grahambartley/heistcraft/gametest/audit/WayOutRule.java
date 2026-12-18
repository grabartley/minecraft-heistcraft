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
    for (final AuditFixture box : site.fixtures(VaultFixture.DEPOSIT_BOX)) {
      final int[] stand = standBeside(walker, box);
      if (stand == null || getsOut.stream().anyMatch(known -> walker.sameSpace(stand, known))) {
        continue;
      }
      if (walker.reachesAny(stand, outside)) {
        getsOut.add(stand);
      } else {
        site.report(
            AuditRule.WAY_OUT,
            box.x(),
            box.y(),
            box.z(),
            "with shutters and cages shut there is no walk from this box to outside");
      }
    }
  }

  private static List<int[]> outsideCells(final AuditSite site) {
    final List<int[]> cells = new ArrayList<>();
    site.waysIn().forEach(cells::addAll);
    return cells;
  }

  private static int[] standBeside(final Walker walker, final AuditFixture box) {
    for (int dx = -HAND_ACROSS; dx <= HAND_ACROSS; dx++) {
      for (int dz = -HAND_ACROSS; dz <= HAND_ACROSS; dz++) {
        if ((dx != 0 || dz != 0) && walker.canStandAt(box.x() + dx, box.y(), box.z() + dz)) {
          return new int[] {box.x() + dx, box.y(), box.z() + dz};
        }
      }
    }
    return null;
  }
}
