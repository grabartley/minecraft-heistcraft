package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LocksmithConfig;
import java.util.List;

public final class LocksmithOptions {

  public static final String SECTION = "locksmith";
  public static final String LOCKSMITH_ENABLED = OptionIds.of(SECTION, "locksmithEnabled");
  public static final String LOCKSMITH_SHOPS_ENABLED =
      OptionIds.of(SECTION, "locksmithShopsEnabled");
  public static final String KEY_COPY_ENABLED = OptionIds.of(SECTION, "keyCopyEnabled");
  public static final String KEY_COPY_EMERALDS = OptionIds.of(SECTION, "keyCopyEmeralds");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              LOCKSMITH_ENABLED,
              config -> config.locksmith().locksmithEnabled(),
              (config, value) ->
                  config.withLocksmith(config.locksmith().withLocksmithEnabled(value))),
          new BooleanOption<>(
              LOCKSMITH_SHOPS_ENABLED,
              config -> config.locksmith().locksmithShopsEnabled(),
              (config, value) ->
                  config.withLocksmith(config.locksmith().withLocksmithShopsEnabled(value))),
          new BooleanOption<>(
              KEY_COPY_ENABLED,
              config -> config.locksmith().keyCopyEnabled(),
              (config, value) ->
                  config.withLocksmith(config.locksmith().withKeyCopyEnabled(value))),
          new IntOption<>(
              KEY_COPY_EMERALDS,
              LocksmithConfig.LOWEST_KEY_COPY_EMERALDS,
              LocksmithConfig.HIGHEST_KEY_COPY_EMERALDS,
              config -> config.locksmith().keyCopyEmeralds(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withLocksmith(config.locksmith().withKeyCopyEmeralds(value)))));

  private static final ConfigSection<HeistCraftConfig> LOCKSMITH_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private LocksmithOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return LOCKSMITH_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
