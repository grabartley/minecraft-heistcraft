package com.grahambartley.moredoors.config.option;

import com.grahambartley.moredoors.config.AutomaticDoorConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import java.util.List;

public final class SlidingOptions {

  public static final String SECTION = "sliding";
  public static final String SLIDING_DOORS_ENABLED = OptionIds.of(SECTION, "slidingDoorsEnabled");
  public static final String SLIDE_TICKS_PER_BLOCK = OptionIds.of(SECTION, "slideTicksPerBlock");
  public static final String AUTOMATIC_OPENING_ENABLED =
      OptionIds.of(SECTION, "automaticOpeningEnabled");
  public static final String AUTOMATIC_DETECTION_DISTANCE =
      OptionIds.of(SECTION, "automaticDetectionDistance");

  private static final List<ConfigOption<MoreDoorsConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              SLIDING_DOORS_ENABLED,
              config -> config.slidingDoors().slidingDoorsEnabled(),
              (config, value) ->
                  config.withSlidingDoors(config.slidingDoors().withSlidingDoorsEnabled(value))),
          new IntOption<>(
              SLIDE_TICKS_PER_BLOCK,
              SlidingDoorConfig.FASTEST_SLIDE_TICKS_PER_BLOCK,
              SlidingDoorConfig.SLOWEST_SLIDE_TICKS_PER_BLOCK,
              config -> config.slidingDoors().slideTicksPerBlock(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withSlidingDoors(
                          config.slidingDoors().withSlideTicksPerBlock(value)))),
          new BooleanOption<>(
              AUTOMATIC_OPENING_ENABLED,
              config -> config.slidingDoors().automatic().enabled(),
              (config, value) ->
                  config.withSlidingDoors(
                      config
                          .slidingDoors()
                          .withAutomatic(config.slidingDoors().automatic().withEnabled(value)))),
          new IntOption<>(
              AUTOMATIC_DETECTION_DISTANCE,
              AutomaticDoorConfig.NEAREST_DETECTION_DISTANCE,
              AutomaticDoorConfig.FARTHEST_DETECTION_DISTANCE,
              config -> config.slidingDoors().automatic().detectionDistance(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withSlidingDoors(
                          config
                              .slidingDoors()
                              .withAutomatic(
                                  config
                                      .slidingDoors()
                                      .automatic()
                                      .withDetectionDistance(value))))));

  private static final ConfigSection<MoreDoorsConfig> SLIDING_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private SlidingOptions() {}

  public static ConfigSection<MoreDoorsConfig> section() {
    return SLIDING_SECTION;
  }

  public static List<ConfigOption<MoreDoorsConfig>> options() {
    return OPTIONS;
  }
}
