package com.grahambartley.moredoors.config.option;

import com.grahambartley.moredoors.config.DoorbellConfig;
import com.grahambartley.moredoors.config.KnockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.SoundReach;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;

public final class KnockingOptions {

  public static final String SECTION = "knocking";
  public static final String KNOCKING_ENABLED = OptionIds.of(SECTION, "knockingEnabled");
  public static final String KNOCK_RADIUS = OptionIds.of(SECTION, "knockRadius");
  public static final String KNOCK_VOLUME = OptionIds.of(SECTION, "knockVolume");
  public static final String DOORBELLS_ENABLED = OptionIds.of(SECTION, "doorbellsEnabled");
  public static final String DOORBELL_RADIUS = OptionIds.of(SECTION, "doorbellRadius");
  public static final String DOORBELL_VOLUME = OptionIds.of(SECTION, "doorbellVolume");
  public static final String DOORBELL_COOLDOWN = OptionIds.of(SECTION, "doorbellCooldown");

  private static final List<ConfigOption<MoreDoorsConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              KNOCKING_ENABLED,
              config -> config.knocking().knocks().enabled(),
              (config, value) -> knocks(config, knocks -> knocks.withEnabled(value))),
          knockNumber(
              KNOCK_RADIUS,
              SoundReach.SMALLEST_RADIUS,
              SoundReach.LARGEST_RADIUS,
              KnockConfig::radius,
              KnockConfig::withRadius),
          knockNumber(
              KNOCK_VOLUME,
              SoundReach.QUIETEST_VOLUME,
              SoundReach.LOUDEST_VOLUME,
              KnockConfig::volume,
              KnockConfig::withVolume),
          new BooleanOption<>(
              DOORBELLS_ENABLED,
              config -> config.knocking().doorbells().enabled(),
              (config, value) -> doorbells(config, doorbells -> doorbells.withEnabled(value))),
          doorbellNumber(
              DOORBELL_RADIUS,
              SoundReach.SMALLEST_RADIUS,
              SoundReach.LARGEST_RADIUS,
              DoorbellConfig::radius,
              DoorbellConfig::withRadius),
          doorbellNumber(
              DOORBELL_VOLUME,
              SoundReach.QUIETEST_VOLUME,
              SoundReach.LOUDEST_VOLUME,
              DoorbellConfig::volume,
              DoorbellConfig::withVolume),
          doorbellNumber(
              DOORBELL_COOLDOWN,
              DoorbellConfig.SHORTEST_COOLDOWN_TICKS,
              DoorbellConfig.LONGEST_COOLDOWN_TICKS,
              DoorbellConfig::cooldownTicks,
              DoorbellConfig::withCooldownTicks));

  private static final ConfigSection<MoreDoorsConfig> KNOCKING_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private KnockingOptions() {}

  public static ConfigSection<MoreDoorsConfig> section() {
    return KNOCKING_SECTION;
  }

  public static List<ConfigOption<MoreDoorsConfig>> options() {
    return OPTIONS;
  }

  private static IntOption<MoreDoorsConfig> knockNumber(
      final String id,
      final int min,
      final int max,
      final ToIntFunction<KnockConfig> reader,
      final BiFunction<KnockConfig, Integer, KnockConfig> writer) {
    return new IntOption<>(
        id,
        min,
        max,
        config -> reader.applyAsInt(config.knocking().knocks()),
        (config, value) ->
            ConfigChange.accepted(knocks(config, knocks -> writer.apply(knocks, value))));
  }

  private static IntOption<MoreDoorsConfig> doorbellNumber(
      final String id,
      final int min,
      final int max,
      final ToIntFunction<DoorbellConfig> reader,
      final BiFunction<DoorbellConfig, Integer, DoorbellConfig> writer) {
    return new IntOption<>(
        id,
        min,
        max,
        config -> reader.applyAsInt(config.knocking().doorbells()),
        (config, value) ->
            ConfigChange.accepted(doorbells(config, doorbells -> writer.apply(doorbells, value))));
  }

  private static MoreDoorsConfig knocks(
      final MoreDoorsConfig config, final UnaryOperator<KnockConfig> change) {
    return config.withKnocking(config.knocking().withKnocks(change));
  }

  private static MoreDoorsConfig doorbells(
      final MoreDoorsConfig config, final UnaryOperator<DoorbellConfig> change) {
    return config.withKnocking(config.knocking().withDoorbells(change));
  }
}
