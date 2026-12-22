package com.grahambartley.heistcraft.gametest.audit;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public final class Joins {

  private static final List<String> SIDES = List.of("north", "east", "south", "west");
  private static final String NETHER_FENCE = "minecraft:nether_brick_fence";
  private static final Set<String> CANNOT_JOIN =
      Set.of(
          "minecraft:barrier",
          "minecraft:carved_pumpkin",
          "minecraft:jack_o_lantern",
          "minecraft:melon",
          "minecraft:pumpkin");

  private Joins() {}

  public static void apply(final AuditGrid grid, final CellSource source) {
    final List<Runnable> joins = new ArrayList<>();
    grid.forEachCell(
        (x, y, z, cell) -> {
          if (joins(cell)) {
            final AuditCell joined = joined(grid, source, x, y, z, cell);
            joins.add(() -> grid.put(x, y, z, joined));
          }
        });
    joins.forEach(Runnable::run);
  }

  static boolean joins(final AuditCell cell) {
    return isPane(cell) || isFence(cell) || isWall(cell);
  }

  private static AuditCell joined(
      final AuditGrid grid,
      final CellSource source,
      final int x,
      final int y,
      final int z,
      final AuditCell cell) {
    final Map<String, String> properties = new TreeMap<>(cell.properties());
    for (final String side : SIDES) {
      final int nx = x + Compass.dx(side);
      final int nz = z + Compass.dz(side);
      final AuditCell beside = grid.contains(nx, y, nz) ? grid.at(nx, y, nz) : AuditCell.AIR;
      final boolean joins = beside != null && joinsTo(cell, beside, side);
      properties.put(side, isWall(cell) ? (joins ? "low" : "none") : Boolean.toString(joins));
    }
    return source.cell(cell.block(), properties);
  }

  static boolean joinsTo(final AuditCell cell, final AuditCell beside, final String side) {
    if (beside.shape().isFull() && !cannotJoin(beside)) {
      return true;
    }
    if (isPane(cell)) {
      return isPane(beside) || isWall(beside);
    }
    if (isFence(cell)) {
      return isFence(beside) && cell.is(NETHER_FENCE) == beside.is(NETHER_FENCE)
          || gateOpensAcross(beside, side);
    }
    return isWall(beside) || isPane(beside) || gateOpensAcross(beside, side);
  }

  private static boolean gateOpensAcross(final AuditCell beside, final String side) {
    if (!beside.named("_fence_gate")) {
      return false;
    }
    final boolean gateAlongZ = Compass.dx(beside.property("facing")) == 0;
    final boolean sideAlongZ = Compass.dx(side) == 0;
    return gateAlongZ != sideAlongZ;
  }

  private static boolean cannotJoin(final AuditCell cell) {
    return cell.named("_leaves") || cell.named("shulker_box") || CANNOT_JOIN.contains(cell.block());
  }

  private static boolean isPane(final AuditCell cell) {
    return cell.named("_pane") || cell.is("minecraft:iron_bars");
  }

  private static boolean isFence(final AuditCell cell) {
    return cell.named("_fence");
  }

  private static boolean isWall(final AuditCell cell) {
    return cell.named("_wall");
  }
}
