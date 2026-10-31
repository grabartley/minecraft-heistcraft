package com.grahambartley.moredoors.config.option;

import com.grahambartley.moredoors.config.GateLeverConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import java.util.List;

public final class GateLeverOptions {

  public static final String SECTION = "gateLevers";
  public static final String GATE_LEVERS_ENABLED = OptionIds.of(SECTION, "gateLeversEnabled");
  public static final String GATE_LEVER_RANGE = OptionIds.of(SECTION, "gateLeverRange");

  private static final List<ConfigOption<MoreDoorsConfig>> OPTIONS =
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

  private static final ConfigSection<MoreDoorsConfig> GATE_LEVERS_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private GateLeverOptions() {}

  public static ConfigSection<MoreDoorsConfig> section() {
    return GATE_LEVERS_SECTION;
  }

  public static List<ConfigOption<MoreDoorsConfig>> options() {
    return OPTIONS;
  }
}
