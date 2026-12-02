package com.grahambartley.heistcraft.structure;

import java.util.List;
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
    final List<LeafBand> bands = DutchDoorParts.bands(structure.height());
    return AnimatedLeafToggle.arrange(
        world,
        structure,
        band -> target.opensRow(bands.get(band).firstRow(), structure.height()),
        opener);
  }
}
