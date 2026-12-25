package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record FenceConfig(
    boolean fenceEnabled, int hideoutChance, int fencePriceScale, boolean stolenOnly) {

  public static final Setting<Boolean> FENCE_ENABLED = Setting.bool("fenceEnabled", true);
  public static final Setting<Integer> HIDEOUT_CHANCE =
      Setting.integer("hideoutChance", 33, 0, 100).unit(SettingUnit.PERCENT);
  public static final Setting<Integer> FENCE_PRICE_SCALE =
      Setting.integer("fencePriceScale", 100, 25, 400).unit(SettingUnit.PERCENT);
  public static final Setting<Boolean> STOLEN_ONLY = Setting.bool("stolenOnly", true);

  static final ConfigSection SECTION =
      ConfigSection.world("fence", FENCE_ENABLED, HIDEOUT_CHANCE, FENCE_PRICE_SCALE, STOLEN_ONLY);

  public static final FenceConfig DEFAULT = from(Setting::defaultValue);

  static FenceConfig from(final SettingReader settings) {
    return new FenceConfig(
        settings.get(FENCE_ENABLED),
        settings.get(HIDEOUT_CHANCE),
        settings.get(FENCE_PRICE_SCALE),
        settings.get(STOLEN_ONLY));
  }

  public boolean refusesStolenElsewhere() {
    return fenceEnabled && stolenOnly;
  }
}
