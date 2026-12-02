package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.BoundsViolation;
import com.grahambartley.heistcraft.config.DoorBounds;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.SizeBound;
import java.util.ArrayList;
import java.util.List;

public final class SizeOptions {

  public static final String SECTION = "size";
  public static final String SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS =
      OptionIds.of(SECTION, "splitWideDoorsIntoDoubleDoors");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS = buildOptions();
  private static final ConfigSection<HeistCraftConfig> SIZE_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private SizeOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return SIZE_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }

  public static String idOf(final SizeBound bound) {
    return OptionIds.of(SECTION, bound.optionName());
  }

  private static List<ConfigOption<HeistCraftConfig>> buildOptions() {
    final List<ConfigOption<HeistCraftConfig>> options = new ArrayList<>();
    for (final SizeBound bound : SizeBound.values()) {
      options.add(
          new IntOption<>(
              idOf(bound),
              bound.lowest(),
              IntOption.UNBOUNDED,
              config -> bound.readFrom(config.multiBlock().bounds()),
              (config, value) -> bound(config, bound, value)));
    }
    options.add(
        new BooleanOption<>(
            SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS,
            config -> config.multiBlock().splitWideDoorsIntoDoubleDoors(),
            (config, value) ->
                config.withMultiBlock(
                    config.multiBlock().withSplitWideDoorsIntoDoubleDoors(value))));
    return List.copyOf(options);
  }

  private static ConfigChange<HeistCraftConfig> bound(
      final HeistCraftConfig config, final SizeBound bound, final int value) {
    final DoorBounds requested = bound.setOn(config.multiBlock().bounds(), value);
    return ConfigChange.unless(
        requested.violation().map(BoundsViolation::translationKey),
        () -> config.withMultiBlock(config.multiBlock().withBounds(requested)));
  }
}
