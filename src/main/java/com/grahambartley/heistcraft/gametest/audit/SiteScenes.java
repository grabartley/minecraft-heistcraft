package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.site.VaultExits;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class SiteScenes {

  private static final String CAGE = "heistcraft:vault_cage";
  private static final String SEALED_DOOR = "heistcraft:sealed_vault_door";
  private static final String SIDE_DOOR = "heistcraft:sculk_door";
  private static final String IRON_DOOR = "minecraft:iron_door";
  private static final String IRON_TRAPDOOR = "minecraft:iron_trapdoor";

  private SiteScenes() {}

  public static AuditGrid doorsShut(final AuditSite site) {
    return site.grid().with(grid -> walledOff(site, grid));
  }

  public static AuditGrid open(final AuditSite site) {
    return site.grid()
        .with(
            grid -> {
              site.sealed()
                  .forEach(
                      door ->
                          door.closedCells()
                              .forEach(cell -> grid.put(cell[0], cell[1], cell[2], AuditCell.AIR)));
              openHinges(site, grid);
              openGrownDoors(grid);
            });
  }

  public static AuditGrid alarm(final AuditSite site) {
    return open(site).with(grid -> dropBarriers(site, grid));
  }

  public static AuditGrid alarmWithSealedDoorsShut(final AuditSite site) {
    return alarm(site).with(grid -> walledOff(site, grid));
  }

  public static boolean keptClear(final AuditSite site, final int x, final int y, final int z) {
    return Stream.of(VaultFixture.SEALED_DOOR, VaultFixture.WAY_OUT, VaultFixture.ENTRANCE)
        .flatMap(kind -> site.fixtures(kind).stream())
        .anyMatch(anchor -> beside(anchor, x, y, z));
  }

  private static boolean beside(final AuditFixture anchor, final int x, final int y, final int z) {
    final int rise = y - anchor.y();
    return Math.abs(x - anchor.x()) <= VaultExits.CLEAR_ACROSS
        && Math.abs(z - anchor.z()) <= VaultExits.CLEAR_ACROSS
        && rise >= -VaultExits.CLEAR_BELOW
        && rise <= VaultExits.CLEAR_ABOVE;
  }

  private static void walledOff(final AuditSite site, final AuditGrid grid) {
    site.sealed()
        .forEach(
            door ->
                door.closedCells()
                    .forEach(cell -> grid.put(cell[0], cell[1], cell[2], AuditCell.WALL)));
    final Map<int[], AuditCell> sideDoors = new HashMap<>();
    grid.forEachCell(
        (x, y, z, cell) -> {
          if (isSideDoor(cell)) {
            sideDoors.put(new int[] {x, y, z}, AuditCell.WALL);
            sideDoors.put(new int[] {x, y + 1, z}, AuditCell.WALL);
          }
        });
    sideDoors.forEach((pos, cell) -> grid.put(pos[0], pos[1], pos[2], cell));
  }

  private static void openGrownDoors(final AuditGrid grid) {
    final List<int[]> cells = new ArrayList<>();
    grid.forEachCell(
        (x, y, z, cell) -> {
          if (cell.is(SEALED_DOOR) || cell.is(SIDE_DOOR)) {
            cells.add(new int[] {x, y, z});
          }
        });
    cells.forEach(cell -> grid.put(cell[0], cell[1], cell[2], AuditCell.AIR));
  }

  private static boolean isSideDoor(final AuditCell cell) {
    return cell.is("heistcraft:side_door_seed") || cell.is(SIDE_DOOR);
  }

  private static void openHinges(final AuditSite site, final AuditGrid grid) {
    final Map<int[], AuditCell> changes = new HashMap<>();
    grid.forEachCell(
        (x, y, z, cell) -> {
          if (opensByHand(cell) || isHatchOverLadder(grid, x, y, z, cell)) {
            final Map<String, String> open = new HashMap<>(cell.properties());
            open.put("open", "true");
            changes.put(new int[] {x, y, z}, site.cells().cell(cell.block(), open));
          }
        });
    changes.forEach((pos, cell) -> grid.put(pos[0], pos[1], pos[2], cell));
  }

  private static boolean opensByHand(final AuditCell cell) {
    return !cell.is(IRON_DOOR)
        && (cell.named("_door") || cell.named("_fence_gate"))
        && cell.block().startsWith("minecraft:");
  }

  private static boolean isHatchOverLadder(
      final AuditGrid grid, final int x, final int y, final int z, final AuditCell cell) {
    return cell.named("_trapdoor") && !cell.is(IRON_TRAPDOOR) && grid.at(x, y - 1, z).climbable();
  }

  private static void dropBarriers(final AuditSite site, final AuditGrid grid) {
    for (final AuditFixture shutter : site.fixtures(VaultFixture.SHUTTER)) {
      if (!keptClear(site, shutter.x(), shutter.y(), shutter.z())) {
        final AuditCell up = grid.at(shutter.x(), shutter.y(), shutter.z());
        final Map<String, String> shut = new HashMap<>(up.properties());
        shut.put("shut", "true");
        shut.put("lowered", "true");
        grid.put(shutter.x(), shutter.y(), shutter.z(), site.cells().cell(up.block(), shut));
      }
    }
    final List<AuditFixture> cages = site.fixtures(VaultFixture.CAGE);
    for (final AuditFixture cage : cages) {
      if (grid.at(cage.x(), cage.y(), cage.z()).isAir()
          && !keptClear(site, cage.x(), cage.y(), cage.z())) {
        grid.put(cage.x(), cage.y(), cage.z(), site.cells().cell(CAGE, Map.of()));
      }
    }
  }
}
