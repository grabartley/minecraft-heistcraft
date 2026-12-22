package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;

public final class GoreOptions {

  public static final String SECTION = "gore";
  public static final String DISMEMBERMENT_ENABLED = OptionIds.of(SECTION, "dismembermentEnabled");
  public static final String PLAYERS_CAN_BE_MAIMED = OptionIds.of(SECTION, "playersCanBeMaimed");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              DISMEMBERMENT_ENABLED,
              config -> config.gore().dismembermentEnabled(),
              (config, value) -> config.withGore(config.gore().withDismembermentEnabled(value))),
          new BooleanOption<>(
              PLAYERS_CAN_BE_MAIMED,
              config -> config.gore().playersCanBeMaimed(),
              (config, value) -> config.withGore(config.gore().withPlayersCanBeMaimed(value))));

  private static final ConfigSection<HeistCraftConfig> GORE_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private GoreOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return GORE_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
