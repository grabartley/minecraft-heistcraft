package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.door.DoorInteractionPipeline;

public enum DoorKind {
  MULTI_BLOCK(DoorInteractionPipeline.STANDARD),
  BOOKSHELF(DoorInteractionPipeline.STANDARD),
  CAMOUFLAGE(DoorInteractionPipeline.STANDARD),
  DYED(DoorInteractionPipeline.STANDARD),
  DUTCH(DoorInteractionPipeline.DUTCH),
  PET(DoorInteractionPipeline.STANDARD),
  SLIDING(DoorInteractionPipeline.STANDARD),
  PORTCULLIS(DoorInteractionPipeline.STANDARD),
  ROLLER_SHUTTER(DoorInteractionPipeline.STANDARD),
  CURTAIN(DoorInteractionPipeline.STANDARD),
  AUTOMATIC(DoorInteractionPipeline.AUTOMATIC),
  VAULT(DoorInteractionPipeline.STANDARD),
  DRAWBRIDGE(DoorInteractionPipeline.STANDARD),
  SALOON(DoorInteractionPipeline.SALOON);

  private final DoorInteractionPipeline defaultPipeline;

  DoorKind(final DoorInteractionPipeline defaultPipeline) {
    this.defaultPipeline = defaultPipeline;
  }

  public boolean rises() {
    return this == PORTCULLIS || this == ROLLER_SHUTTER;
  }

  public boolean villagersLeaveIt() {
    return rises() || this == DRAWBRIDGE || this == VAULT || this == CAMOUFLAGE;
  }

  public boolean parts() {
    return this == CURTAIN || this == AUTOMATIC;
  }

  public boolean drawnInTheWorld() {
    return !rises() && !parts() && this != SLIDING && this != VAULT && this != DRAWBRIDGE;
  }

  public DoorInteractionPipeline defaultPipeline() {
    return defaultPipeline;
  }
}
