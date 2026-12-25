package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.ConfigValues;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record MultiBlockConfig(
    int minDoorHeight,
    int maxDoorHeight,
    int minDoorWidth,
    int maxDoorWidth,
    boolean splitWideDoorsIntoDoubleDoors) {

  private static final String MIN_HEIGHT_ABOVE_MAX =
      "heistcraft.bounds.min_height_above_max_height";
  private static final String MIN_WIDTH_ABOVE_MAX = "heistcraft.bounds.min_width_above_max_width";

  public static final Setting<Integer> MIN_DOOR_HEIGHT =
      Setting.integer("minDoorHeight", 2, 2, Integer.MAX_VALUE)
          .unit(SettingUnit.BLOCKS)
          .rule(
              MultiBlockConfig::heightsInOrder,
              MIN_HEIGHT_ABOVE_MAX,
              MultiBlockConfig::lowerMinHeight);
  public static final Setting<Integer> MAX_DOOR_HEIGHT =
      Setting.integer("maxDoorHeight", 5, 2, Integer.MAX_VALUE)
          .unit(SettingUnit.BLOCKS)
          .rule(
              MultiBlockConfig::heightsInOrder,
              MIN_HEIGHT_ABOVE_MAX,
              MultiBlockConfig::lowerMinHeight);
  public static final Setting<Integer> MIN_DOOR_WIDTH =
      Setting.integer("minDoorWidth", 1, 1, Integer.MAX_VALUE)
          .unit(SettingUnit.BLOCKS)
          .rule(
              MultiBlockConfig::widthsInOrder,
              MIN_WIDTH_ABOVE_MAX,
              MultiBlockConfig::lowerMinWidth);
  public static final Setting<Integer> MAX_DOOR_WIDTH =
      Setting.integer("maxDoorWidth", 5, 1, Integer.MAX_VALUE)
          .unit(SettingUnit.BLOCKS)
          .rule(
              MultiBlockConfig::widthsInOrder,
              MIN_WIDTH_ABOVE_MAX,
              MultiBlockConfig::lowerMinWidth);
  public static final Setting<Boolean> SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS =
      Setting.bool("splitWideDoorsIntoDoubleDoors", true);

  static final ConfigSection SECTION =
      ConfigSection.world(
              "size",
              MIN_DOOR_HEIGHT,
              MAX_DOOR_HEIGHT,
              MIN_DOOR_WIDTH,
              MAX_DOOR_WIDTH,
              SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS)
          .jsonKey("multiBlock");

  public static final MultiBlockConfig DEFAULT = from(Setting::defaultValue);

  static MultiBlockConfig from(final SettingReader settings) {
    return new MultiBlockConfig(
        settings.get(MIN_DOOR_HEIGHT),
        settings.get(MAX_DOOR_HEIGHT),
        settings.get(MIN_DOOR_WIDTH),
        settings.get(MAX_DOOR_WIDTH),
        settings.get(SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS));
  }

  private static boolean heightsInOrder(final ConfigValues values) {
    return values.get(MIN_DOOR_HEIGHT) <= values.get(MAX_DOOR_HEIGHT);
  }

  private static boolean widthsInOrder(final ConfigValues values) {
    return values.get(MIN_DOOR_WIDTH) <= values.get(MAX_DOOR_WIDTH);
  }

  private static ConfigValues lowerMinHeight(final ConfigValues values) {
    return values.with(MIN_DOOR_HEIGHT, values.get(MAX_DOOR_HEIGHT));
  }

  private static ConfigValues lowerMinWidth(final ConfigValues values) {
    return values.with(MIN_DOOR_WIDTH, values.get(MAX_DOOR_WIDTH));
  }
}
