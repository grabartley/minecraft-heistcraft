package com.grahambartley.moredoors.config.option;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import java.util.List;

public final class HatchOptions {

  public static final String SECTION = "hatches";
  public static final String TRAPDOOR_LOCKS_ENABLED = OptionIds.of(SECTION, "trapdoorLocksEnabled");

  private static final List<ConfigOption<MoreDoorsConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              TRAPDOOR_LOCKS_ENABLED,
              config -> config.hatches().trapdoorLocksEnabled(),
              (config, value) ->
                  config.withHatches(config.hatches().withTrapdoorLocksEnabled(value))));

  private static final ConfigSection<MoreDoorsConfig> HATCH_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private HatchOptions() {}

  public static ConfigSection<MoreDoorsConfig> section() {
    return HATCH_SECTION;
  }

  public static List<ConfigOption<MoreDoorsConfig>> options() {
    return OPTIONS;
  }
}
