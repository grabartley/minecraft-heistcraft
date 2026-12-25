package com.grahambartley.heistcraft.door;

import com.grahambartley.heistcraft.config.WorldConfig;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;

public final class AutomaticDoorHandler implements DoorInteractionHandler {

  @Override
  public ActionResult handle(final DoorInteractionContext context) {
    if (!(context.world() instanceof ServerWorld world)
        || WorldConfig.current().slidingDoors().opensAutomaticDoorsOnApproach()) {
      return ActionResult.PASS;
    }
    return DoorStructures.at(world, context.pos())
        .map(
            structure ->
                DoorStructureToggle.flip(world, structure, context.player())
                    ? ActionResult.SUCCESS
                    : ActionResult.FAIL)
        .orElse(ActionResult.PASS);
  }
}
