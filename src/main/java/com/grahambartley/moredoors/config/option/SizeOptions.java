package com.grahambartley.moredoors.config.option;

import com.grahambartley.moredoors.config.BoundsViolation;
import com.grahambartley.moredoors.config.DoorBounds;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.SizeBound;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.text.Text;

public final class SizeOptions {

  public static final String SECTION = "size";
  public static final String SPLIT_WIDE_DOORS_INTO_DOUBLE_DOORS =
      OptionIds.of(SECTION, "splitWideDoorsIntoDoubleDoors");

  private static final List<ConfigOption<MoreDoorsConfig>> OPTIONS = buildOptions();
  private static final ConfigSection<MoreDoorsConfig> SIZE_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private SizeOptions() {}

  public static ConfigSection<MoreDoorsConfig> section() {
    return SIZE_SECTION;
  }

  public static List<ConfigOption<MoreDoorsConfig>> options() {
    return OPTIONS;
  }

  public static String idOf(final SizeBound bound) {
    return OptionIds.of(SECTION, bound.optionName());
  }

  private static List<ConfigOption<MoreDoorsConfig>> buildOptions() {
    final List<ConfigOption<MoreDoorsConfig>> options = new ArrayList<>();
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

  private static ConfigChange<MoreDoorsConfig> bound(
      final MoreDoorsConfig config, final SizeBound bound, final int value) {
    final DoorBounds requested = bound.setOn(config.multiBlock().bounds(), value);
    final Optional<BoundsViolation> violation = requested.violation();
    if (violation.isPresent()) {
      return ConfigChange.rejected(Text.translatable(violation.get().translationKey()));
    }
    return ConfigChange.accepted(config.withMultiBlock(config.multiBlock().withBounds(requested)));
  }
}
