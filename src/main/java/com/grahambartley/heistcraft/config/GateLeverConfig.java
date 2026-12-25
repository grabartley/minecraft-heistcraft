package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record GateLeverConfig(boolean gateLeversEnabled, int gateLeverRange) {

  public static final Setting<Boolean> GATE_LEVERS_ENABLED =
      Setting.bool("gateLeversEnabled", true);
  public static final Setting<Integer> GATE_LEVER_RANGE =
      Setting.integer("gateLeverRange", 16, 1, 64).unit(SettingUnit.BLOCKS);

  static final ConfigSection SECTION =
      ConfigSection.world("gateLevers", GATE_LEVERS_ENABLED, GATE_LEVER_RANGE);

  public static final GateLeverConfig DEFAULT = from(Setting::defaultValue);

  static GateLeverConfig from(final SettingReader settings) {
    return new GateLeverConfig(settings.get(GATE_LEVERS_ENABLED), settings.get(GATE_LEVER_RANGE));
  }
}
