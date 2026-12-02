package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.GateLeverConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;

public final class GateLeverOptions {

  public static final String SECTION = "gateLevers";
  public static final String GATE_LEVERS_ENABLED = OptionIds.of(SECTION, "gateLeversEnabled");
  public static final String GATE_LEVER_RANGE = OptionIds.of(SECTION, "gateLeverRange");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              GATE_LEVERS_ENABLED,
              config -> config.gateLevers().gateLeversEnabled(),
              (config, value) ->
                  config.withGateLevers(config.gateLevers().withGateLeversEnabled(value))),
          new IntOption<>(
              GATE_LEVER_RANGE,
              GateLeverConfig.LOWEST_GATE_LEVER_RANGE,
              GateLeverConfig.HIGHEST_GATE_LEVER_RANGE,
              config -> config.gateLevers().gateLeverRange(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withGateLevers(config.gateLevers().withGateLeverRange(value)))));

  private static final ConfigSection<HeistCraftConfig> GATE_LEVERS_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private GateLeverOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return GATE_LEVERS_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
