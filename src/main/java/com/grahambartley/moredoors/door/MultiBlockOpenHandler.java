package com.grahambartley.moredoors.door;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.DoorStructures;
import net.minecraft.block.DoorBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;

public final class MultiBlockOpenHandler implements DoorInteractionHandler {

  @Override
  public ActionResult handle(final DoorInteractionContext context) {
    if (!(context.world() instanceof ServerWorld world)
        || !DoorBlock.canOpenByHand(context.state())) {
      return ActionResult.PASS;
    }
    return DoorStructures.at(world, context.pos())
        .map(
            structure ->
                DoorStructureToggle.setOpen(
                        world,
                        structure,
                        !DoorStructureToggle.isOpen(world, structure),
                        context.player())
                    ? ActionResult.SUCCESS
                    : refuse(world, structure, context))
        .orElse(ActionResult.PASS);
  }

  private static boolean reportsItsOwn(final ServerWorld world, final DoorStructure structure) {
    return world.getBlockState(structure.origin()).getBlock() instanceof BaseDoorBlock door
        && door.reportsItsOwnRefusals();
  }

  private static ActionResult refuse(
      final ServerWorld world,
      final DoorStructure structure,
      final DoorInteractionContext context) {
    if (!DoorStructureToggle.isOpen(world, structure)
        && !reportsItsOwn(world, structure)
        && !DoorStructureToggle.hasRoomToSwing(world, structure)) {
      DoorStructureToggle.tellNoRoomToSwing(context.player());
    }
    return ActionResult.FAIL;
  }
}
