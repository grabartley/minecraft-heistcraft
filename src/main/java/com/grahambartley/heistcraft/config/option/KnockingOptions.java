package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.DoorbellConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.KnockConfig;
import com.grahambartley.heistcraft.config.KnockingConfig;
import com.grahambartley.heistcraft.config.SoundReach;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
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

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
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

  private static final ConfigSection<HeistCraftConfig> KNOCKING_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private KnockingOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return KNOCKING_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }

  private static IntOption<HeistCraftConfig> knockNumber(
      final String id,
      final int min,
      final int max,
      final ToIntFunction<KnockConfig> reader,
      final BiFunction<KnockConfig, Integer, KnockConfig> writer) {
    return number(id, min, max, KnockingConfig::knocks, KnockingConfig::withKnocks, reader, writer);
  }

  private static IntOption<HeistCraftConfig> doorbellNumber(
      final String id,
      final int min,
      final int max,
      final ToIntFunction<DoorbellConfig> reader,
      final BiFunction<DoorbellConfig, Integer, DoorbellConfig> writer) {
    return number(
        id, min, max, KnockingConfig::doorbells, KnockingConfig::withDoorbells, reader, writer);
  }

  private static <T> IntOption<HeistCraftConfig> number(
      final String id,
      final int min,
      final int max,
      final Function<KnockingConfig, T> part,
      final BiFunction<KnockingConfig, UnaryOperator<T>, KnockingConfig> change,
      final ToIntFunction<T> reader,
      final BiFunction<T, Integer, T> writer) {
    return new IntOption<>(
        id,
        min,
        max,
        config -> reader.applyAsInt(part.apply(config.knocking())),
        (config, value) ->
            ConfigChange.accepted(
                config.withKnocking(
                    change.apply(config.knocking(), current -> writer.apply(current, value)))));
  }

  private static HeistCraftConfig knocks(
      final HeistCraftConfig config, final UnaryOperator<KnockConfig> change) {
    return config.withKnocking(config.knocking().withKnocks(change));
  }

  private static HeistCraftConfig doorbells(
      final HeistCraftConfig config, final UnaryOperator<DoorbellConfig> change) {
    return config.withKnocking(config.knocking().withDoorbells(change));
  }
}
