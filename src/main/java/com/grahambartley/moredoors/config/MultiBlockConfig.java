package com.grahambartley.moredoors.config;

public record MultiBlockConfig(
    int minDoorHeight,
    int maxDoorHeight,
    int minDoorWidth,
    int maxDoorWidth,
    boolean splitWideDoorsIntoDoubleDoors) {

  public static final int LOWEST_DOOR_HEIGHT = 2;
  public static final int HIGHEST_DOOR_HEIGHT = 5;
  public static final int NARROWEST_DOOR_WIDTH = 1;
  public static final int WIDEST_DOOR_WIDTH = 5;

  public static final int DEFAULT_MIN_DOOR_HEIGHT = LOWEST_DOOR_HEIGHT;
  public static final int DEFAULT_MAX_DOOR_HEIGHT = HIGHEST_DOOR_HEIGHT;
  public static final int DEFAULT_MIN_DOOR_WIDTH = NARROWEST_DOOR_WIDTH;
  public static final int DEFAULT_MAX_DOOR_WIDTH = WIDEST_DOOR_WIDTH;
  public static final boolean DEFAULT_SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS = true;

  public static final MultiBlockConfig DEFAULT =
      new MultiBlockConfig(
          DEFAULT_MIN_DOOR_HEIGHT,
          DEFAULT_MAX_DOOR_HEIGHT,
          DEFAULT_MIN_DOOR_WIDTH,
          DEFAULT_MAX_DOOR_WIDTH,
          DEFAULT_SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS);

  public MultiBlockConfig {
    minDoorHeight = Math.clamp(minDoorHeight, LOWEST_DOOR_HEIGHT, HIGHEST_DOOR_HEIGHT);
    maxDoorHeight = Math.clamp(maxDoorHeight, LOWEST_DOOR_HEIGHT, HIGHEST_DOOR_HEIGHT);
    minDoorWidth = Math.clamp(minDoorWidth, NARROWEST_DOOR_WIDTH, WIDEST_DOOR_WIDTH);
    maxDoorWidth = Math.clamp(maxDoorWidth, NARROWEST_DOOR_WIDTH, WIDEST_DOOR_WIDTH);
    minDoorHeight = Math.min(minDoorHeight, maxDoorHeight);
    minDoorWidth = Math.min(minDoorWidth, maxDoorWidth);
  }
}
