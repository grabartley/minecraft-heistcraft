package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.config.PickDurations;
import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.config.PickingViolation;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Predicate;

public final class LockOptions {

  public static final String SECTION = "locks";
  public static final String LOCKS_ENABLED = OptionIds.of(SECTION, "locksEnabled");
  public static final String LOCKPICKING_ENABLED = OptionIds.of(SECTION, "lockpickingEnabled");
  public static final String KEYRING_CAPACITY = OptionIds.of(SECTION, "keyringCapacity");
  public static final String DROP_LOCK_ON_BREAK = OptionIds.of(SECTION, "dropLockOnBreak");
  public static final String MINIGAME_ENABLED = OptionIds.of(SECTION, "minigameEnabled");

  private static final String PICK_DURATION_SEGMENT = "pickDuration";

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS = buildOptions();
  private static final ConfigSection<HeistCraftConfig> LOCK_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private LockOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return LOCK_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }

  public static String pickDurationIdOf(final PickTier tier) {
    return OptionIds.of(SECTION, PICK_DURATION_SEGMENT, tier.optionName());
  }

  private static List<ConfigOption<HeistCraftConfig>> buildOptions() {
    final List<ConfigOption<HeistCraftConfig>> options = new ArrayList<>();
    options.add(toggle(LOCKS_ENABLED, LockConfig::locksEnabled, LockConfig::withLocksEnabled));
    options.add(
        toggle(
            LOCKPICKING_ENABLED,
            LockConfig::lockpickingEnabled,
            LockConfig::withLockpickingEnabled));
    options.add(
        new IntOption<>(
            KEYRING_CAPACITY,
            LockConfig.SMALLEST_KEYRING_CAPACITY,
            LockConfig.LARGEST_KEYRING_CAPACITY,
            config -> config.locks().keyringCapacity(),
            (config, value) ->
                ConfigChange.accepted(
                    config.withLocks(config.locks().withKeyringCapacity(value)))));
    options.add(
        toggle(DROP_LOCK_ON_BREAK, LockConfig::dropLockOnBreak, LockConfig::withDropLockOnBreak));
    for (final PickTier tier : PickTier.values()) {
      options.add(
          new IntOption<>(
              pickDurationIdOf(tier),
              PickDurations.FEWEST_TICKS,
              IntOption.UNBOUNDED,
              config -> config.locks().picking().durations().ticksFor(tier),
              (config, value) -> pickDuration(config, tier, value)));
    }
    options.add(
        toggle(
            MINIGAME_ENABLED,
            locks -> locks.picking().minigameEnabled(),
            (locks, enabled) ->
                locks.withPicking(picking -> picking.withMinigameEnabled(enabled))));
    return List.copyOf(options);
  }

  private static BooleanOption<HeistCraftConfig> toggle(
      final String id,
      final Predicate<LockConfig> reader,
      final BiFunction<LockConfig, Boolean, LockConfig> writer) {
    return new BooleanOption<>(
        id,
        config -> reader.test(config.locks()),
        (config, value) -> config.withLocks(writer.apply(config.locks(), value)));
  }

  private static ConfigChange<HeistCraftConfig> pickDuration(
      final HeistCraftConfig config, final PickTier tier, final int ticks) {
    final LockConfig locks = config.locks();
    final PickDurations requested = tier.setOn(locks.picking().durations(), ticks);
    return ConfigChange.unless(
        requested.violation().map(PickingViolation::translationKey),
        () -> config.withLocks(locks.withPicking(locks.picking().withDurations(requested))));
  }
}
