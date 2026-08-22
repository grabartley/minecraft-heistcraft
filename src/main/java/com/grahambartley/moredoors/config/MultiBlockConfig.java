package com.grahambartley.moredoors.config;

public record MultiBlockConfig(
    int maxDoorHeight, int maxDoorWidth, boolean splitWideDoorsIntoDoubleDoors) {

  public static final int MIN_DOOR_HEIGHT = 2;
  public static final int MAX_DOOR_HEIGHT = 5;
  public static final int MIN_DOOR_WIDTH = 1;
  public static final int MAX_DOOR_WIDTH = 5;

  public static final int DEFAULT_MAX_DOOR_HEIGHT = 5;
  public static final int DEFAULT_MAX_DOOR_WIDTH = 5;
  public static final boolean DEFAULT_SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS = true;

  public static final MultiBlockConfig DEFAULT =
      new MultiBlockConfig(
          DEFAULT_MAX_DOOR_HEIGHT,
          DEFAULT_MAX_DOOR_WIDTH,
          DEFAULT_SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS);

  public MultiBlockConfig {
    maxDoorHeight = Math.clamp(maxDoorHeight, MIN_DOOR_HEIGHT, MAX_DOOR_HEIGHT);
    maxDoorWidth = Math.clamp(maxDoorWidth, MIN_DOOR_WIDTH, MAX_DOOR_WIDTH);
  }
}
