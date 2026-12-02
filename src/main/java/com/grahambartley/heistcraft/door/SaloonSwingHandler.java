package com.grahambartley.heistcraft.door;

import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.ActionResult;

public final class SaloonSwingHandler implements DoorInteractionHandler {

  @Override
  public ActionResult handle(final DoorInteractionContext context) {
    if (!(context.state().getBlock() instanceof SaloonDoorBlock leaf)
        || !DoorBlock.canOpenByHand(context.state())) {
      return ActionResult.PASS;
    }
    leaf.swingTo(
        context.world(),
        context.pos(),
        context.state(),
        SaloonDoorBlock.nextSwingFor(context.state(), context.pos(), context.player()),
        context.player());
    return ActionResult.SUCCESS;
  }
}
