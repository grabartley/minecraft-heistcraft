package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.ConfigValues;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record HatchConfig(
    int minHatchSize, int maxHatchSize, boolean splitWideHatches, boolean trapdoorLocksEnabled) {

  private static final String MIN_ABOVE_MAX = "heistcraft.bounds.min_hatch_above_max_hatch";

  public static final Setting<Integer> MIN_HATCH_SIZE =
      Setting.integer("minHatchSize", 1, 1, Integer.MAX_VALUE)
          .unit(SettingUnit.BLOCKS)
          .rule(HatchConfig::sizesInOrder, MIN_ABOVE_MAX, HatchConfig::lowerMinSize);
  public static final Setting<Integer> MAX_HATCH_SIZE =
      Setting.integer("maxHatchSize", 5, 1, Integer.MAX_VALUE)
          .unit(SettingUnit.BLOCKS)
          .rule(HatchConfig::sizesInOrder, MIN_ABOVE_MAX, HatchConfig::lowerMinSize);
  public static final Setting<Boolean> SPLIT_WIDE_HATCHES = Setting.bool("splitWideHatches", true);
  public static final Setting<Boolean> TRAPDOOR_LOCKS_ENABLED =
      Setting.bool("trapdoorLocksEnabled", true);

  static final ConfigSection SECTION =
      ConfigSection.world(
          "hatches", MIN_HATCH_SIZE, MAX_HATCH_SIZE, SPLIT_WIDE_HATCHES, TRAPDOOR_LOCKS_ENABLED);

  public static final HatchConfig DEFAULT = from(Setting::defaultValue);

  static HatchConfig from(final SettingReader settings) {
    return new HatchConfig(
        settings.get(MIN_HATCH_SIZE),
        settings.get(MAX_HATCH_SIZE),
        settings.get(SPLIT_WIDE_HATCHES),
        settings.get(TRAPDOOR_LOCKS_ENABLED));
  }

  private static boolean sizesInOrder(final ConfigValues values) {
    return values.get(MIN_HATCH_SIZE) <= values.get(MAX_HATCH_SIZE);
  }

  private static ConfigValues lowerMinSize(final ConfigValues values) {
    return values.with(MIN_HATCH_SIZE, values.get(MAX_HATCH_SIZE));
  }
}
