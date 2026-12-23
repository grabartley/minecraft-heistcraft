package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

final class ReachRule {

  private static final Set<VaultFixture> MACHINERY =
      EnumSet.of(
          VaultFixture.BELL,
          VaultFixture.FLUID_SOURCE,
          VaultFixture.DROP_FLOOR,
          VaultFixture.CAGE,
          VaultFixture.CHAIN,
          VaultFixture.CATALYST,
          VaultFixture.DROWNED_POST);
  private static final Set<VaultFixture> HANDLED =
      EnumSet.of(
          VaultFixture.DEPOSIT_BOX,
          VaultFixture.LOCKER,
          VaultFixture.CREW_BOX,
          VaultFixture.TWIN_KEYHOLE,
          VaultFixture.RESCUE_BOX,
          VaultFixture.BELL_PULL,
          VaultFixture.SEALED_DOOR);
  private static final int HAND_ACROSS = 2;
  private static final int HAND_BELOW = 2;
  private static final int HAND_ABOVE = 1;
  private static final int LAMP_ACROSS = 3;
  private static final int LAMP_BELOW = 5;
  private static final int LAMP_ABOVE = 1;
  private static final int ROOF_SEARCH = 8;
  private static final int CLEAR_OF_THE_STRUCTURE = 3;

  private ReachRule() {}

  static void check(final AuditSite site) {
    final AuditGrid open = site.openScene();
    final Walker walker = new Walker(open, Body.PLAYER, Stride.WALK);
    final LongOpenHashSet everywhere = new LongOpenHashSet();
    final LongOpenHashSet nodes = new LongOpenHashSet();
    final List<WalkMap> maps = site.waysWalked();
    for (int index = 0; index < maps.size(); index++) {
      final WalkMap map = maps.get(index);
      everywhere.addAll(map.cellsStood());
      nodes.addAll(map.nodes());
      final String from = "from the way in at " + describe(site.waysIn().get(index));
      site.fixtures().forEach(fixture -> fixture(site, map, fixture, from));
      ladders(site, open, map, from);
      doors(site, open, map, from);
    }
    rooms(site, open, walker, everywhere, nodes);
    entranceOnFoot(site, open);
  }

  private static void entranceOnFoot(final AuditSite site, final AuditGrid open) {
    if (site.waysIn().isEmpty()) {
      return;
    }
    final List<Near> doors =
        site.fixtures(VaultFixture.ENTRANCE).stream()
            .map(entrance -> new Near(entrance.x(), entrance.y(), entrance.z(), 0, 1, 1))
            .toList();
    final WalkMap stepped =
        new Walker(open, Body.PLAYER, Stride.STEPS_ONLY).untilReached(stepStarts(site), doors);
    for (final Near door : doors) {
      if (!door.reachedBy(stepped)) {
        site.report(
            AuditRule.ENTRANCE_STEPS,
            door.x(),
            door.y(),
            door.z(),
            "the door can only be reached by jumping, not by walking up steps");
      }
    }
  }

  private static List<int[]> stepStarts(final AuditSite site) {
    if (!site.inWorld()) {
      return site.waysIn().getFirst();
    }
    final List<int[]> ground = new ArrayList<>();
    for (final long cell : site.waysWalked().getFirst().cellsStood()) {
      final int x = WalkMap.keyX(cell);
      final int y = WalkMap.keyY(cell);
      final int z = WalkMap.keyZ(cell);
      if (site.isTerrain(x, y - 1, z)
          && site.grid().at(x, y - 1, z).hasBody()
          && !site.builtNear(x, y, z, CLEAR_OF_THE_STRUCTURE)) {
        ground.add(new int[] {x, y, z});
      }
    }
    return ground;
  }

  private static String describe(final List<int[]> way) {
    if (way.isEmpty()) {
      return "nowhere, no spot around the site can be stood on";
    }
    final int[] cell = way.getFirst();
    return cell[0] + "," + cell[1] + "," + cell[2];
  }

  private static boolean touched(final WalkMap map, final AuditFixture fixture) {
    if (HANDLED.contains(fixture.kind())) {
      return map.reachesNear(
          fixture.x(), fixture.y(), fixture.z(), HAND_ACROSS, HAND_BELOW, HAND_ABOVE);
    }
    if (fixture.kind() == VaultFixture.LAMP || fixture.kind() == VaultFixture.SHUTTER) {
      return map.reachesNear(
          fixture.x(), fixture.y(), fixture.z(), LAMP_ACROSS, LAMP_BELOW, LAMP_ABOVE);
    }
    return map.reachesNear(fixture.x(), fixture.y(), fixture.z(), 0, 1, 1);
  }

  private static void fixture(
      final AuditSite site, final WalkMap map, final AuditFixture fixture, final String from) {
    if (!MACHINERY.contains(fixture.kind()) && !touched(map, fixture)) {
      site.report(
          AuditRule.REACH,
          fixture.x(),
          fixture.y(),
          fixture.z(),
          fixture.kind().asString() + " cannot be reached " + from);
    }
  }

  private static void ladders(
      final AuditSite site, final AuditGrid open, final WalkMap map, final String from) {
    open.forEachCell(
        (x, y, z, cell) -> {
          if (cell.climbable()
              && !open.at(x, y - 1, z).climbable()
              && !map.reachesNear(x, y, z, 1, 1, 1)
              && !touchesAnywhereUp(open, map, x, y, z)) {
            site.report(AuditRule.LADDER, x, y, z, "ladder cannot be reached " + from);
          }
        });
  }

  private static boolean touchesAnywhereUp(
      final AuditGrid open, final WalkMap map, final int x, final int y, final int z) {
    for (int top = y; open.at(x, top, z).climbable(); top++) {
      if (map.reachesNear(x, top, z, 1, 1, 1)) {
        return true;
      }
    }
    return false;
  }

  private static void doors(
      final AuditSite site, final AuditGrid open, final WalkMap map, final String from) {
    open.forEachCell(
        (x, y, z, cell) -> {
          if (cell.named("_door")
              && "lower".equals(cell.property("half"))
              && !map.reachesNear(x, y, z, 1, 1, 1)) {
            site.report(AuditRule.REACH, x, y, z, cell.block() + " cannot be reached " + from);
          }
        });
  }

  private static void rooms(
      final AuditSite site,
      final AuditGrid open,
      final Walker walker,
      final LongOpenHashSet walked,
      final LongOpenHashSet nodes) {
    final LongOpenHashSet seen = new LongOpenHashSet(walked);
    open.forEachCell(
        (x, y, z, cell) -> {
          if (seen.contains(WalkMap.key(x, y, z))
              || cell.hasBody()
              || cell.water()
              || open.at(x, y + 1, z).hasBody()
              || !site.inPiece(x, y, z)
              || !open.at(x, y - 1, z).hasBody()
              || !roofed(open, x, y, z)) {
            return;
          }
          final Optional<Long> node = walker.standing(x, y, z);
          if (node.isEmpty() || nodes.contains(node.get().longValue())) {
            return;
          }
          final WalkMap pocket = walker.pocketFrom(node.get(), nodes);
          nodes.addAll(pocket.nodes());
          final boolean isNew = pocket.cellsStood().longStream().noneMatch(seen::contains);
          seen.addAll(pocket.cellsStood());
          if (isNew
              && !pocket.leaks()
              && hasOpenFloor(open, pocket)
              && !site.excusesAnyOf(AuditRule.ROOM, pocket.cellsStood())
              && site.holdsBuilt(pocket.cellsStood())) {
            site.report(
                AuditRule.ROOM, x, y, z, "a room of " + pocket.cells() + " cells has no way in");
          }
        });
  }

  private static boolean hasOpenFloor(final AuditGrid open, final WalkMap pocket) {
    return pocket.cellsStood().longStream().anyMatch(cell -> isMiddleOfFloor(open, pocket, cell));
  }

  private static boolean isMiddleOfFloor(
      final AuditGrid open, final WalkMap pocket, final long cell) {
    final int x = WalkMap.keyX(cell);
    final int y = WalkMap.keyY(cell);
    final int z = WalkMap.keyZ(cell);
    for (int dx = -1; dx <= 1; dx++) {
      for (int dz = -1; dz <= 1; dz++) {
        if (!pocket.reaches(x + dx, y, z + dz) || open.at(x + dx, y + 2, z + dz).hasBody()) {
          return false;
        }
      }
    }
    return true;
  }

  private static boolean roofed(final AuditGrid open, final int x, final int y, final int z) {
    for (int up = 2; up <= ROOF_SEARCH; up++) {
      if (open.at(x, y + up, z).hasBody()) {
        return true;
      }
    }
    return false;
  }
}
