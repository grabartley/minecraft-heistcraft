package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class MobReachRule {

  private static final int PULL_REACH = 2;
  private static final int PLACE_REACH = 1;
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
    final WalkMap map = mapFor(walker, post, goals(site, post), walked);
    pulls(site, post).forEach(pull -> toPull(site, map, post, pull));
    places(site, post).forEach(place -> toPlace(site, map, post, place, body));
  }

  private static List<AuditFixture> pulls(final AuditSite site, final AuditFixture post) {
    return post.kind() == VaultFixture.BELLRINGER_POST
        ? site.fixtures(VaultFixture.BELL_PULL)
        : List.of();
  }

  private static List<AuditFixture> places(final AuditSite site, final AuditFixture post) {
    final List<AuditFixture> places = new ArrayList<>();
    if (post.kind() == VaultFixture.TURNKEY_POST || post.kind() == VaultFixture.BARRACKS) {
      places.addAll(site.fixtures(VaultFixture.ROUTE));
    }
    if (post.kind() != VaultFixture.BOSS_POST) {
      places.addAll(site.fixtures(VaultFixture.ENTRANCE));
    }
    return places;
  }

  private static List<Near> goals(final AuditSite site, final AuditFixture post) {
    final List<Near> goals = new ArrayList<>();
    pulls(site, post).forEach(pull -> goals.add(Near.around(pull, PULL_REACH)));
    places(site, post).forEach(place -> goals.add(Near.around(place, PLACE_REACH)));
    return goals;
  }

  private static WalkMap mapFor(
      final Walker walker,
      final AuditFixture post,
      final List<Near> goals,
      final Map<int[], WalkMap> walked) {
    final int[] at = {post.x(), post.y(), post.z()};
    for (final Map.Entry<int[], WalkMap> known : walked.entrySet()) {
      if (known.getValue().reaches(at[0], at[1], at[2])
          && walker.reachesAny(at, List.of(known.getKey()))) {
        return known.getValue();
      }
    }
    final WalkMap map = walker.untilReached(List.of(at), goals);
    walked.put(at, map);
    return map;
  }

  private static void toPull(
      final AuditSite site, final WalkMap map, final AuditFixture post, final AuditFixture pull) {
    if (!Near.around(pull, PULL_REACH).reachedBy(map)) {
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
    if (!Near.around(place, PLACE_REACH).reachedBy(map)) {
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
