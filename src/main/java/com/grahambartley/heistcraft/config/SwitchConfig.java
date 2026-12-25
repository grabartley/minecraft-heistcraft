package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record SwitchConfig(
    boolean keyholesEnabled,
    int keyholePulseTicks,
    boolean keyholeLatchEnabled,
    boolean keyholePickingEnabled) {

  public static final Setting<Boolean> KEYHOLES_ENABLED = Setting.bool("keyholesEnabled", true);
  public static final Setting<Integer> KEYHOLE_PULSE_TICKS =
      Setting.integer("keyholePulseTicks", 100, 20, 1200).unit(SettingUnit.TICKS);
  public static final Setting<Boolean> KEYHOLE_LATCH_ENABLED =
      Setting.bool("keyholeLatchEnabled", true);
  public static final Setting<Boolean> KEYHOLE_PICKING_ENABLED =
      Setting.bool("keyholePickingEnabled", true);

  static final ConfigSection SECTION =
      ConfigSection.world(
          "switches",
          KEYHOLES_ENABLED,
          KEYHOLE_PULSE_TICKS,
          KEYHOLE_LATCH_ENABLED,
          KEYHOLE_PICKING_ENABLED);

  public static final SwitchConfig DEFAULT = from(Setting::defaultValue);

  static SwitchConfig from(final SettingReader settings) {
    return new SwitchConfig(
        settings.get(KEYHOLES_ENABLED),
        settings.get(KEYHOLE_PULSE_TICKS),
        settings.get(KEYHOLE_LATCH_ENABLED),
        settings.get(KEYHOLE_PICKING_ENABLED));
  }
}
