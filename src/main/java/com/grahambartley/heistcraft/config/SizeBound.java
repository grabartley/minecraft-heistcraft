package com.grahambartley.heistcraft.config;

public enum SizeBound {
  MIN_DOOR_HEIGHT("minDoorHeight", DoorBounds.LOWEST_HEIGHT),
  MAX_DOOR_HEIGHT("maxDoorHeight", DoorBounds.LOWEST_HEIGHT),
  MIN_DOOR_WIDTH("minDoorWidth", DoorBounds.NARROWEST_WIDTH),
  MAX_DOOR_WIDTH("maxDoorWidth", DoorBounds.NARROWEST_WIDTH);

  private final String optionName;
  private final int lowest;

  SizeBound(final String optionName, final int lowest) {
    this.optionName = optionName;
    this.lowest = lowest;
  }

  public String optionName() {
    return optionName;
  }

  public int lowest() {
    return lowest;
  }

  public int readFrom(final DoorBounds bounds) {
    return switch (this) {
      case MIN_DOOR_HEIGHT -> bounds.minHeight();
      case MAX_DOOR_HEIGHT -> bounds.maxHeight();
      case MIN_DOOR_WIDTH -> bounds.minWidth();
      case MAX_DOOR_WIDTH -> bounds.maxWidth();
    };
  }

  public DoorBounds setOn(final DoorBounds bounds, final int value) {
    return switch (this) {
      case MIN_DOOR_HEIGHT ->
          new DoorBounds(value, bounds.maxHeight(), bounds.minWidth(), bounds.maxWidth());
      case MAX_DOOR_HEIGHT ->
          new DoorBounds(bounds.minHeight(), value, bounds.minWidth(), bounds.maxWidth());
      case MIN_DOOR_WIDTH ->
          new DoorBounds(bounds.minHeight(), bounds.maxHeight(), value, bounds.maxWidth());
      case MAX_DOOR_WIDTH ->
          new DoorBounds(bounds.minHeight(), bounds.maxHeight(), bounds.minWidth(), value);
    };
  }
}
