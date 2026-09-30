package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.door.DoorInteractionPipeline;

public enum DoorKind {
  MULTI_BLOCK(DoorInteractionPipeline.STANDARD),
  SLIDING(DoorInteractionPipeline.STANDARD),
  SALOON(DoorInteractionPipeline.SALOON);

  private final DoorInteractionPipeline defaultPipeline;

  DoorKind(final DoorInteractionPipeline defaultPipeline) {
    this.defaultPipeline = defaultPipeline;
  }

  public DoorInteractionPipeline defaultPipeline() {
    return defaultPipeline;
  }
}
