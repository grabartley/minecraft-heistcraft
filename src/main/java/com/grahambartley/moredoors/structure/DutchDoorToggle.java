package com.grahambartley.moredoors.structure;

import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;

public final class DutchDoorToggle {

  private DutchDoorToggle() {}

  public static DutchDoorState stateOf(final ServerWorld world, final DoorStructure structure) {
    return DutchDoorState.of(
        DoorStructureToggle.isRowOpen(world, structure, 0),
        DoorStructureToggle.isRowOpen(world, structure, structure.height() - 1));
  }

  public static boolean moveTo(
      final ServerWorld world,
      final DoorStructure structure,
      final DutchDoorState target,
      final Entity opener) {
    final DutchDoorState current = stateOf(world, structure);
    if (current == target) {
      return false;
    }
    return DoorStructureToggle.arrange(
        world,
        structure,
        row -> target.opensRow(row, structure.height()),
        target.isMoreOpenThan(current),
        opener);
  }
}
