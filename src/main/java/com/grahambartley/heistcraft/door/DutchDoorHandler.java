package com.grahambartley.heistcraft.door;

import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.structure.DutchDoorParts;
import com.grahambartley.heistcraft.structure.DutchDoorState;
import com.grahambartley.heistcraft.structure.DutchDoorToggle;
import net.minecraft.block.DoorBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;

public final class DutchDoorHandler implements DoorInteractionHandler {

  @Override
  public ActionResult handle(final DoorInteractionContext context) {
    if (!(context.world() instanceof ServerWorld world)
        || !DoorBlock.canOpenByHand(context.state())) {
      return ActionResult.PASS;
    }
    return DoorStructures.at(world, context.pos())
        .map(structure -> operate(world, structure, context))
        .orElse(ActionResult.PASS);
  }

  private static ActionResult operate(
      final ServerWorld world,
      final DoorStructure structure,
      final DoorInteractionContext context) {
    final int row = context.pos().getY() - structure.origin().getY();
    final DutchDoorState current = DutchDoorToggle.stateOf(world, structure);
    final DutchDoorState target =
        current.afterClicking(DutchDoorParts.isUpper(row, structure.height()));
    if (DutchDoorToggle.moveTo(world, structure, target, context.player())) {
      return ActionResult.SUCCESS;
    }
    if (target.isMoreOpenThan(current)
        && !DoorStructureToggle.hasRoomFor(
            world, structure, opening -> target.opensRow(opening, structure.height()))) {
      DoorStructureToggle.tellNoRoomToSwing(context.player());
    }
    return ActionResult.FAIL;
  }
}
