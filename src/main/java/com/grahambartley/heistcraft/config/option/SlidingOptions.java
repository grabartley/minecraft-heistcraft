package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.AutomaticDoorConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;

public final class SlidingOptions {

  public static final String SECTION = "sliding";
  public static final String SLIDING_DOORS_ENABLED = OptionIds.of(SECTION, "slidingDoorsEnabled");
  public static final String AUTOMATIC_OPENING_ENABLED =
      OptionIds.of(SECTION, "automaticOpeningEnabled");
  public static final String AUTOMATIC_DETECTION_DISTANCE =
      OptionIds.of(SECTION, "automaticDetectionDistance");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              SLIDING_DOORS_ENABLED,
              config -> config.slidingDoors().slidingDoorsEnabled(),
              (config, value) ->
                  config.withSlidingDoors(config.slidingDoors().withSlidingDoorsEnabled(value))),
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

  private static final ConfigSection<HeistCraftConfig> SLIDING_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private SlidingOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return SLIDING_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
