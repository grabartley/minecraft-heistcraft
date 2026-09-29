package com.grahambartley.moredoors.config.option;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.PickDurations;
import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.config.PickingViolation;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.text.Text;

public final class LockOptions {

  public static final String SECTION = "locks";
  public static final String LOCKS_ENABLED = OptionIds.of(SECTION, "locksEnabled");
  public static final String LOCKPICKING_ENABLED = OptionIds.of(SECTION, "lockpickingEnabled");
  public static final String KEYRING_CAPACITY = OptionIds.of(SECTION, "keyringCapacity");
  public static final String DROP_LOCK_ON_BREAK = OptionIds.of(SECTION, "dropLockOnBreak");
  public static final String PICK_DURATION = "pickDuration";
  public static final String MINIGAME_ENABLED = OptionIds.of(SECTION, "minigameEnabled");

  private static final List<ConfigOption<MoreDoorsConfig>> OPTIONS = buildOptions();
  private static final ConfigSection<MoreDoorsConfig> LOCK_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private LockOptions() {}

  public static ConfigSection<MoreDoorsConfig> section() {
    return LOCK_SECTION;
  }

  public static List<ConfigOption<MoreDoorsConfig>> options() {
    return OPTIONS;
  }

  public static String pickDurationIdOf(final PickTier tier) {
    return OptionIds.of(SECTION, PICK_DURATION, tier.optionName());
  }

  private static List<ConfigOption<MoreDoorsConfig>> buildOptions() {
    final List<ConfigOption<MoreDoorsConfig>> options = new ArrayList<>();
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

  private static BooleanOption<MoreDoorsConfig> toggle(
      final String id,
      final Predicate<LockConfig> reader,
      final BiFunction<LockConfig, Boolean, LockConfig> writer) {
    return new BooleanOption<>(
        id,
        config -> reader.test(config.locks()),
        (config, value) -> config.withLocks(writer.apply(config.locks(), value)));
  }

  private static ConfigChange<MoreDoorsConfig> pickDuration(
      final MoreDoorsConfig config, final PickTier tier, final int ticks) {
    final LockConfig locks = config.locks();
    final PickDurations requested = tier.setOn(locks.picking().durations(), ticks);
    final Optional<PickingViolation> violation = requested.violation();
    if (violation.isPresent()) {
      return ConfigChange.rejected(Text.translatable(violation.get().translationKey()));
    }
    return ConfigChange.accepted(
        config.withLocks(locks.withPicking(locks.picking().withDurations(requested))));
  }
}
