package com.grahambartley.moredoors.door;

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
                    : ActionResult.FAIL)
        .orElse(ActionResult.PASS);
  }
}
