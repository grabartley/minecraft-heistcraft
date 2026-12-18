package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.D;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.DECK;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.H;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.HX0;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.HX1;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.HZ0;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.HZ1;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.ROOF;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.W;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.x;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.z;

import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import java.util.stream.Stream;

final class Gatehouse {

  record Corbels(List<Pos> cells, String reason) {}

  private static final String TOWER_BASE_REASON =
      "the underside of a tower base steps in like a corbel";

  static final List<Corbels> CORBELS =
      List.of(
          new Corbels(
              List.of(
                  new Pos(15, 3, 16), new Pos(18, 3, 13), new Pos(18, 3, 19), new Pos(21, 3, 16)),
              "a keel fin tapers to a point under the hull"),
          new Corbels(
              List.of(new Pos(15, 13, 3), new Pos(21, 13, 3)),
              "the foot of a buttress steps out from the hull like a corbel"),
          new Corbels(List.of(new Pos(3, 12, 26), new Pos(33, 12, 26)), TOWER_BASE_REASON));

  static final Corbels WIDE_TOWER_CORBELS =
      new Corbels(
          List.of(new Pos(2, 11, 8), new Pos(34, 11, 8), new Pos(27, 11, 1), new Pos(9, 11, 1)),
          TOWER_BASE_REASON);

  private Gatehouse() {}

  static List<Corbels> corbelsOf(final String variant) {
    return variant.equals("a")
        ? CORBELS
        : Stream.concat(CORBELS.stream(), Stream.of(WIDE_TOWER_CORBELS)).toList();
  }

  static Template build(final String variant) {
    final Template t = new Template("vault/black_treasury/gatehouse_" + variant, W, H, D);
    GatehouseHull.build(t);
    GatehouseInterior.build(t, variant);
    GatehouseFittings.build(t);
    towers(t, variant);
    chainAnchors(t);
    t.carve(0, ROOF);
    for (final Corbels corbels : corbelsOf(variant)) {
      for (final Pos cell : corbels.cells()) {
        t.exempt(cell.x(), cell.y(), cell.z(), "OVERHANG", corbels.reason());
      }
    }
    final String finalState = "minecraft:polished_blackstone";
    t.jigsaw(
        x(14),
        DECK,
        D - 1,
        "south",
        "treasury_door",
        "treasury_room",
        TreasuryLayout.POOL + "vault_room",
        finalState,
        "aligned",
        "north",
        0);
    for (final String side : new String[] {"west", "east"}) {
      t.jigsaw(
          side.equals("west") ? 0 : W - 1,
          DECK,
          z(13),
          side,
          "treasury_gate",
          "treasury_bridge",
          TreasuryLayout.POOL + "bridge",
          finalState,
          "aligned",
          "north",
          0);
    }
    return t;
  }

  private static void towers(final Template t, final String variant) {
    final boolean a = variant.equals("a");
    for (final int[] c : new int[][] {{HX0 + 1, HZ0 + 1}, {HX1 - 1, HZ0 + 1}}) {
      Towers.tower(t, c[0], c[1], a ? 3 : 4, DECK - 2, ROOF + 8);
    }
    for (final int[] c : new int[][] {{HX0 + 1, HZ1 - 2}, {HX1 - 1, HZ1 - 2}}) {
      if (a) {
        Towers.tower(t, c[0], c[1], 3, DECK - 2, ROOF + 5);
      } else {
        Towers.flatTower(t, c[0], c[1], 3, DECK - 2, ROOF + 5);
      }
    }
  }

  private static void chainAnchors(final Template t) {
    for (final int[] c : new int[][] {{x(9), z(7)}, {x(19), z(7)}, {x(9), z(20)}, {x(19), z(20)}}) {
      final int cx = c[0];
      final int cz = c[1];
      for (int dx = -2; dx < 3; dx++) {
        for (int dz = -2; dz < 3; dz++) {
          t.set(
              cx + dx,
              ROOF + 1,
              cz + dz,
              Math.abs(dx) + Math.abs(dz) == 4 ? "gilded_blackstone" : "polished_blackstone");
        }
      }
      ChainRig.heavyChain(t, cx, cz, ROOF + 2, H - 7);
      VaultFixtures.marker(t, cx, ROOF + 3, cz, "chain");
      ChainRig.anchor(t, cx, cz, H - 6);
    }
    ChainRig.beam(t, x(9), x(19), z(7), H - 5);
    ChainRig.beam(t, x(9), x(19), z(20), H - 5);
  }
}
