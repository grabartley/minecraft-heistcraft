package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class MobReachRule {

  private static final int PULL_REACH = 2;
  private static final Map<VaultFixture, Body> POSTS =
      Map.of(
          VaultFixture.TURNKEY_POST, Body.TURNKEY,
          VaultFixture.BELLRINGER_POST, Body.BELLRINGER,
          VaultFixture.CLERK_POST, Body.CLERK,
          VaultFixture.BAILIFF_POST, Body.BAILIFF,
          VaultFixture.BARRACKS, Body.TURNKEY,
          VaultFixture.BOSS_POST, Body.AUDITOR);

  private MobReachRule() {}

  static void check(final AuditSite site) {
    final AuditGrid open = SiteScenes.open(site);
    POSTS.forEach(
        (kind, body) -> {
          final Walker walker = new Walker(open, body, Stride.MOB);
          final Map<int[], WalkMap> walked = new LinkedHashMap<>();
          for (final AuditFixture post : site.fixtures(kind)) {
            walk(site, walker, post, body, walked);
          }
        });
  }

  private static void walk(
      final AuditSite site,
      final Walker walker,
      final AuditFixture post,
      final Body body,
      final Map<int[], WalkMap> walked) {
    if (!walker.canStandAt(post.x(), post.y(), post.z())) {
      site.report(
          AuditRule.MOB_REACH,
          post.x(),
          post.y(),
          post.z(),
          body.name() + " does not fit at its " + post.kind().asString());
      return;
    }
    final WalkMap map = mapFor(walker, post, walked);
    if (post.kind() == VaultFixture.BELLRINGER_POST) {
      site.fixtures(VaultFixture.BELL_PULL).forEach(pull -> toPull(site, map, post, pull));
    }
    if (post.kind() == VaultFixture.TURNKEY_POST || post.kind() == VaultFixture.BARRACKS) {
      site.fixtures(VaultFixture.ROUTE).forEach(route -> toPlace(site, map, post, route, body));
    }
    if (post.kind() != VaultFixture.BOSS_POST) {
      final List<AuditFixture> entrance = site.fixtures(VaultFixture.ENTRANCE);
      entrance.forEach(door -> toPlace(site, map, post, door, body));
    }
  }

  private static WalkMap mapFor(
      final Walker walker, final AuditFixture post, final Map<int[], WalkMap> walked) {
    final int[] at = {post.x(), post.y(), post.z()};
    for (final Map.Entry<int[], WalkMap> known : walked.entrySet()) {
      if (known.getValue().reaches(at[0], at[1], at[2])
          && walker.reachesAny(at, List.of(known.getKey()))) {
        return known.getValue();
      }
    }
    final WalkMap map = walker.from(at[0], at[1], at[2]);
    walked.put(at, map);
    return map;
  }

  private static void toPull(
      final AuditSite site, final WalkMap map, final AuditFixture post, final AuditFixture pull) {
    if (!map.reachesNear(pull.x(), pull.y(), pull.z(), PULL_REACH, PULL_REACH, PULL_REACH)) {
      site.report(
          AuditRule.MOB_REACH,
          pull.x(),
          pull.y(),
          pull.z(),
          "bellringer at "
              + post.x()
              + ","
              + post.y()
              + ","
              + post.z()
              + " cannot reach this pull");
    }
  }

  private static void toPlace(
      final AuditSite site,
      final WalkMap map,
      final AuditFixture post,
      final AuditFixture place,
      final Body body) {
    if (!map.reachesNear(place.x(), place.y(), place.z(), 1, 1, 1)) {
      site.report(
          AuditRule.MOB_REACH,
          post.x(),
          post.y(),
          post.z(),
          body.name()
              + " cannot walk to "
              + place.kind().asString()
              + " at "
              + place.x()
              + ","
              + place.y()
              + ","
              + place.z());
    }
  }
}
