package com.grahambartley.moredoors.config.option;

import com.grahambartley.moredoors.config.BoundsViolation;
import com.grahambartley.moredoors.config.HatchConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import java.util.List;

public final class HatchOptions {

  public static final String SECTION = "hatches";
  public static final String MIN_HATCH_SIZE = OptionIds.of(SECTION, "minHatchSize");
  public static final String MAX_HATCH_SIZE = OptionIds.of(SECTION, "maxHatchSize");
  public static final String SPLIT_WIDE_HATCHES = OptionIds.of(SECTION, "splitWideHatches");
  public static final String TRAPDOOR_LOCKS_ENABLED = OptionIds.of(SECTION, "trapdoorLocksEnabled");

  private static final List<ConfigOption<MoreDoorsConfig>> OPTIONS =
      List.of(
          new IntOption<>(
              MIN_HATCH_SIZE,
              HatchConfig.LOWEST_HATCH_SIZE,
              IntOption.UNBOUNDED,
              config -> config.hatches().minHatchSize(),
              (config, value) ->
                  ConfigChange.unless(
                      HatchConfig.violationOf(value, config.hatches().maxHatchSize())
                          .map(BoundsViolation::translationKey),
                      () -> config.withHatches(config.hatches().withMinHatchSize(value)))),
          new IntOption<>(
              MAX_HATCH_SIZE,
              HatchConfig.LOWEST_HATCH_SIZE,
              IntOption.UNBOUNDED,
              config -> config.hatches().maxHatchSize(),
              (config, value) ->
                  ConfigChange.unless(
                      HatchConfig.violationOf(config.hatches().minHatchSize(), value)
                          .map(BoundsViolation::translationKey),
                      () -> config.withHatches(config.hatches().withMaxHatchSize(value)))),
          new BooleanOption<>(
              SPLIT_WIDE_HATCHES,
              config -> config.hatches().splitWideHatches(),
              (config, value) -> config.withHatches(config.hatches().withSplitWideHatches(value))),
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
