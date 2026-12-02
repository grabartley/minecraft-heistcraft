package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LootConfig;
import java.util.List;

public final class LootOptions {

  public static final String SECTION = "loot";
  public static final String WORLD_LOOT_ENABLED = OptionIds.of(SECTION, "worldLootEnabled");
  public static final String WORLD_LOOT_WEIGHT = OptionIds.of(SECTION, "worldLootWeight");
  public static final String LOCK_LOOT_ENABLED = OptionIds.of(SECTION, "lockLootEnabled");
  public static final String PICK_LOOT_ENABLED = OptionIds.of(SECTION, "pickLootEnabled");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              WORLD_LOOT_ENABLED,
              config -> config.loot().worldLootEnabled(),
              (config, value) -> config.withLoot(config.loot().withWorldLootEnabled(value))),
          new IntOption<>(
              WORLD_LOOT_WEIGHT,
              LootConfig.LOWEST_WEIGHT,
              LootConfig.HIGHEST_WEIGHT,
              config -> config.loot().worldLootWeight(),
              (config, value) ->
                  ConfigChange.accepted(config.withLoot(config.loot().withWorldLootWeight(value)))),
          new BooleanOption<>(
              LOCK_LOOT_ENABLED,
              config -> config.loot().lockLootEnabled(),
              (config, value) -> config.withLoot(config.loot().withLockLootEnabled(value))),
          new BooleanOption<>(
              PICK_LOOT_ENABLED,
              config -> config.loot().pickLootEnabled(),
              (config, value) -> config.withLoot(config.loot().withPickLootEnabled(value))));

  private static final ConfigSection<HeistCraftConfig> LOOT_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private LootOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return LOOT_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
