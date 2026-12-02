package com.grahambartley.heistcraft.door;

import java.util.List;
import net.minecraft.util.ActionResult;

public final class DoorInteractionPipeline {

  public static final DoorInteractionPipeline STANDARD =
      of(new MultiBlockOpenHandler(), new OpenDoorHandler());

  public static final DoorInteractionPipeline DUTCH =
      of(new DutchDoorHandler(), new OpenDoorHandler());

  public static final DoorInteractionPipeline SALOON = of(new SaloonSwingHandler());

  public static final DoorInteractionPipeline AUTOMATIC = of(new AutomaticDoorHandler());

  private final List<DoorInteractionHandler> handlers;

  private DoorInteractionPipeline(final List<DoorInteractionHandler> handlers) {
    this.handlers = handlers;
  }

  public static DoorInteractionPipeline of(final DoorInteractionHandler... handlers) {
    return new DoorInteractionPipeline(List.of(handlers));
  }

  public List<DoorInteractionHandler> handlers() {
    return handlers;
  }

  public ActionResult resolve(final DoorInteractionContext context) {
    for (final DoorInteractionHandler handler : handlers) {
      final ActionResult result = handler.handle(context);
      if (result != ActionResult.PASS) {
        return result;
      }
    }
    return ActionResult.PASS;
  }
}
