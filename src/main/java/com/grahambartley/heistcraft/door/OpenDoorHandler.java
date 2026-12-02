package com.grahambartley.heistcraft.door;

import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.ActionResult;

public final class OpenDoorHandler implements DoorInteractionHandler {

  @Override
  public ActionResult handle(final DoorInteractionContext context) {
    final BlockState state = context.state();
    if (!(state.getBlock() instanceof DoorBlock door) || !DoorBlock.canOpenByHand(state)) {
      return ActionResult.PASS;
    }
    door.setOpen(context.player(), context.world(), state, context.pos(), !door.isOpen(state));
    return ActionResult.SUCCESS;
  }
}
