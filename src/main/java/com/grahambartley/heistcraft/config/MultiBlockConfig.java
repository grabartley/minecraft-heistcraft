package com.grahambartley.heistcraft.config;

public record MultiBlockConfig(
    int minDoorHeight,
    int maxDoorHeight,
    int minDoorWidth,
    int maxDoorWidth,
    boolean splitWideDoorsIntoDoubleDoors) {

  public static final int DEFAULT_MIN_DOOR_HEIGHT = DoorBounds.LOWEST_HEIGHT;
  public static final int DEFAULT_MAX_DOOR_HEIGHT = 5;
  public static final int DEFAULT_MIN_DOOR_WIDTH = DoorBounds.NARROWEST_WIDTH;
  public static final int DEFAULT_MAX_DOOR_WIDTH = 5;
  public static final boolean DEFAULT_SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS = true;

  public static final MultiBlockConfig DEFAULT =
      new MultiBlockConfig(
          DEFAULT_MIN_DOOR_HEIGHT,
          DEFAULT_MAX_DOOR_HEIGHT,
          DEFAULT_MIN_DOOR_WIDTH,
          DEFAULT_MAX_DOOR_WIDTH,
          DEFAULT_SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS);

  public MultiBlockConfig {
    final DoorBounds adopted =
        new DoorBounds(minDoorHeight, maxDoorHeight, minDoorWidth, maxDoorWidth).clamped();
    minDoorHeight = adopted.minHeight();
    maxDoorHeight = adopted.maxHeight();
    minDoorWidth = adopted.minWidth();
    maxDoorWidth = adopted.maxWidth();
  }

  public DoorBounds bounds() {
    return new DoorBounds(minDoorHeight, maxDoorHeight, minDoorWidth, maxDoorWidth);
  }

  public MultiBlockConfig withBounds(final DoorBounds bounds) {
    return new MultiBlockConfig(
        bounds.minHeight(),
        bounds.maxHeight(),
        bounds.minWidth(),
        bounds.maxWidth(),
        splitWideDoorsIntoDoubleDoors);
  }

  public MultiBlockConfig withSplitWideDoorsIntoDoubleDoors(final boolean splitting) {
    return new MultiBlockConfig(
        minDoorHeight, maxDoorHeight, minDoorWidth, maxDoorWidth, splitting);
  }
}
