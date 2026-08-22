package com.grahambartley.moredoors.door;

import net.minecraft.util.ActionResult;

@FunctionalInterface
public interface DoorInteractionHandler {
  ActionResult handle(DoorInteractionContext context);
}
