package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class BellRule {

  private static final int HAND_ACROSS = 2;
  private static final int HAND_BELOW = 2;
  private static final int HAND_ABOVE = 1;

  private BellRule() {}

  private static double distance(final AuditFixture one, final AuditFixture two) {
    final double dx = one.x() - two.x();
    final double dy = one.y() - two.y();
    final double dz = one.z() - two.z();
    return dx * dx + dy * dy + dz * dz;
  }

  static void check(final AuditSite site) {
    final List<AuditFixture> bells = site.fixtures(VaultFixture.BELL);
    final List<AuditFixture> pulls = site.fixtures(VaultFixture.BELL_PULL);
    final Set<AuditFixture> linked = new HashSet<>();
    final List<WalkMap> maps = site.waysWalked();
    for (final AuditFixture pull : pulls) {
      bells.stream()
          .min(Comparator.comparingDouble(bell -> distance(bell, pull)))
          .ifPresent(
              bell -> {
                if (maps.stream().allMatch(map -> touches(map, pull))) {
                  linked.add(bell);
                } else {
                  site.report(
                      AuditRule.BELL_PULL_REACH,
                      pull.x(),
                      pull.y(),
                      pull.z(),
                      "this bell pull cannot be reached on foot");
                }
              });
    }
    for (final AuditFixture bell : bells) {
      if (!linked.contains(bell)) {
        site.report(
            AuditRule.BELL_PULL, bell.x(), bell.y(), bell.z(), "this bell has no reachable pull");
      }
    }
  }

  private static boolean touches(final WalkMap map, final AuditFixture pull) {
    return map.reachesNear(pull.x(), pull.y(), pull.z(), HAND_ACROSS, HAND_BELOW, HAND_ABOVE);
  }
}
