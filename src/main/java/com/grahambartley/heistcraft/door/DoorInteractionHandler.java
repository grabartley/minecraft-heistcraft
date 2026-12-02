package com.grahambartley.heistcraft.door;

import net.minecraft.util.ActionResult;

@FunctionalInterface
public interface DoorInteractionHandler {
  ActionResult handle(DoorInteractionContext context);
}
