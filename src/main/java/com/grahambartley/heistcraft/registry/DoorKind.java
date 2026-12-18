package com.grahambartley.heistcraft.registry;

import com.grahambartley.heistcraft.door.DoorInteractionPipeline;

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

  public boolean swingsALeaf() {
    return switch (this) {
      case MULTI_BLOCK, BOOKSHELF, CAMOUFLAGE, DYED, DUTCH, PET, VAULT, DRAWBRIDGE -> true;
      case SLIDING, PORTCULLIS, ROLLER_SHUTTER, CURTAIN, AUTOMATIC, SALOON -> false;
    };
  }

  public boolean parts() {
    return this == CURTAIN || this == AUTOMATIC;
  }

  public DoorInteractionPipeline defaultPipeline() {
    return defaultPipeline;
  }
}
