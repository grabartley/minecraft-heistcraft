package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.SwitchConfig;
import java.util.List;

public final class SwitchOptions {

  public static final String SECTION = "switches";
  public static final String KEYHOLES_ENABLED = OptionIds.of(SECTION, "keyholesEnabled");
  public static final String KEYHOLE_PULSE_TICKS = OptionIds.of(SECTION, "keyholePulseTicks");
  public static final String KEYHOLE_LATCH_ENABLED = OptionIds.of(SECTION, "keyholeLatchEnabled");
  public static final String KEYHOLE_PICKING_ENABLED =
      OptionIds.of(SECTION, "keyholePickingEnabled");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              KEYHOLES_ENABLED,
              config -> config.switches().keyholesEnabled(),
              (config, value) -> config.withSwitches(config.switches().withKeyholesEnabled(value))),
          new IntOption<>(
              KEYHOLE_PULSE_TICKS,
              SwitchConfig.LOWEST_KEYHOLE_PULSE_TICKS,
              SwitchConfig.HIGHEST_KEYHOLE_PULSE_TICKS,
              config -> config.switches().keyholePulseTicks(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withSwitches(config.switches().withKeyholePulseTicks(value)))),
          new BooleanOption<>(
              KEYHOLE_LATCH_ENABLED,
              config -> config.switches().keyholeLatchEnabled(),
              (config, value) ->
                  config.withSwitches(config.switches().withKeyholeLatchEnabled(value))),
          new BooleanOption<>(
              KEYHOLE_PICKING_ENABLED,
              config -> config.switches().keyholePickingEnabled(),
              (config, value) ->
                  config.withSwitches(config.switches().withKeyholePickingEnabled(value))));

  private static final ConfigSection<HeistCraftConfig> SWITCHES_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private SwitchOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return SWITCHES_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
