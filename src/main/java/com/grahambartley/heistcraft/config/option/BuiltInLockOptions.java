package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.BuiltInLockConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class BuiltInLockOptions {

  public static final String SECTION = "builtInLocks";
  public static final String ENABLED = OptionIds.of(SECTION, "builtInLocksEnabled");
  public static final String VAULT_DOOR_METAL = OptionIds.of(SECTION, "vaultDoorMetal");
  public static final String NETHERITE_DOOR_METAL = OptionIds.of(SECTION, "netheriteDoorMetal");
  public static final String VAULT_HATCH_METAL = OptionIds.of(SECTION, "vaultHatchMetal");
  public static final String STARTS_LOCKED = OptionIds.of(SECTION, "builtInStartsLocked");
  public static final String VAULT_DOOR_SECONDS = OptionIds.of(SECTION, "vaultDoorSeconds");

  private static final List<String> METALS =
      LockMetal.softestFirst().stream().map(LockMetal::metal).toList();

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              ENABLED,
              config -> config.builtInLocks().builtInLocksEnabled(),
              (config, value) ->
                  config.withBuiltInLocks(config.builtInLocks().withBuiltInLocksEnabled(value))),
          metal(
              VAULT_DOOR_METAL,
              BuiltInLockConfig::vaultDoorMetal,
              BuiltInLockConfig::withVaultDoorMetal),
          metal(
              NETHERITE_DOOR_METAL,
              BuiltInLockConfig::netheriteDoorMetal,
              BuiltInLockConfig::withNetheriteDoorMetal),
          metal(
              VAULT_HATCH_METAL,
              BuiltInLockConfig::vaultHatchMetal,
              BuiltInLockConfig::withVaultHatchMetal),
          new BooleanOption<>(
              STARTS_LOCKED,
              config -> config.builtInLocks().builtInStartsLocked(),
              (config, value) ->
                  config.withBuiltInLocks(config.builtInLocks().withBuiltInStartsLocked(value))),
          new IntOption<>(
              VAULT_DOOR_SECONDS,
              BuiltInLockConfig.LOWEST_VAULT_DOOR_SECONDS,
              BuiltInLockConfig.HIGHEST_VAULT_DOOR_SECONDS,
              config -> config.builtInLocks().vaultDoorSeconds(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withBuiltInLocks(config.builtInLocks().withVaultDoorSeconds(value)))));

  private static final ConfigSection<HeistCraftConfig> BUILT_IN_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private BuiltInLockOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return BUILT_IN_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }

  private static ChoiceOption<HeistCraftConfig> metal(
      final String id,
      final Function<BuiltInLockConfig, LockMetal> reader,
      final BiFunction<BuiltInLockConfig, LockMetal, BuiltInLockConfig> writer) {
    return new ChoiceOption<>(
        id,
        METALS,
        config -> reader.apply(config.builtInLocks()).metal(),
        (config, value) ->
            config.withBuiltInLocks(writer.apply(config.builtInLocks(), LockMetal.named(value))));
  }
}
