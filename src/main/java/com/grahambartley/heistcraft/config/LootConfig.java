package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record LootConfig(
    boolean worldLootEnabled,
    int worldLootWeight,
    boolean lockLootEnabled,
    boolean pickLootEnabled) {

  public static final Setting<Boolean> WORLD_LOOT_ENABLED = Setting.bool("worldLootEnabled", true);
  public static final Setting<Integer> WORLD_LOOT_WEIGHT =
      Setting.integer("worldLootWeight", 100, 0, 500).unit(SettingUnit.PERCENT);
  public static final Setting<Boolean> LOCK_LOOT_ENABLED = Setting.bool("lockLootEnabled", true);
  public static final Setting<Boolean> PICK_LOOT_ENABLED = Setting.bool("pickLootEnabled", true);

  static final ConfigSection SECTION =
      ConfigSection.world(
          "loot", WORLD_LOOT_ENABLED, WORLD_LOOT_WEIGHT, LOCK_LOOT_ENABLED, PICK_LOOT_ENABLED);

  public static final LootConfig DEFAULT = from(Setting::defaultValue);

  static LootConfig from(final SettingReader settings) {
    return new LootConfig(
        settings.get(WORLD_LOOT_ENABLED),
        settings.get(WORLD_LOOT_WEIGHT),
        settings.get(LOCK_LOOT_ENABLED),
        settings.get(PICK_LOOT_ENABLED));
  }
}
