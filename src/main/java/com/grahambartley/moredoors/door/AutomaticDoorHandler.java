package com.grahambartley.moredoors.door;

import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.DoorStructures;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;

public final class AutomaticDoorHandler implements DoorInteractionHandler {

  @Override
  public ActionResult handle(final DoorInteractionContext context) {
    if (!(context.world() instanceof ServerWorld world)
        || ServerConfigHolder.current().slidingDoors().opensAutomaticDoorsOnApproach()) {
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
