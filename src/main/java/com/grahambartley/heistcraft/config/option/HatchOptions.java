package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.BoundsViolation;
import com.grahambartley.heistcraft.config.HatchConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;

public final class HatchOptions {

  public static final String SECTION = "hatches";
  public static final String MIN_HATCH_SIZE = OptionIds.of(SECTION, "minHatchSize");
  public static final String MAX_HATCH_SIZE = OptionIds.of(SECTION, "maxHatchSize");
  public static final String SPLIT_WIDE_HATCHES = OptionIds.of(SECTION, "splitWideHatches");
  public static final String TRAPDOOR_LOCKS_ENABLED = OptionIds.of(SECTION, "trapdoorLocksEnabled");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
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

  private static final ConfigSection<HeistCraftConfig> HATCH_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private HatchOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return HATCH_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
