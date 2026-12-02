package com.grahambartley.heistcraft.config;

public record LootConfig(
    boolean worldLootEnabled,
    int worldLootWeight,
    boolean lockLootEnabled,
    boolean pickLootEnabled) {

  public static final boolean DEFAULT_WORLD_LOOT_ENABLED = true;
  public static final int DEFAULT_WORLD_LOOT_WEIGHT = 100;
  public static final boolean DEFAULT_LOCK_LOOT_ENABLED = true;
  public static final boolean DEFAULT_PICK_LOOT_ENABLED = true;
  public static final int LOWEST_WEIGHT = 0;
  public static final int HIGHEST_WEIGHT = 500;

  public static final LootConfig DEFAULT =
      new LootConfig(
          DEFAULT_WORLD_LOOT_ENABLED,
          DEFAULT_WORLD_LOOT_WEIGHT,
          DEFAULT_LOCK_LOOT_ENABLED,
          DEFAULT_PICK_LOOT_ENABLED);

  public LootConfig {
    worldLootWeight = Math.clamp(worldLootWeight, LOWEST_WEIGHT, HIGHEST_WEIGHT);
  }

  public LootConfig withWorldLootEnabled(final boolean updated) {
    return new LootConfig(updated, worldLootWeight, lockLootEnabled, pickLootEnabled);
  }

  public LootConfig withWorldLootWeight(final int updated) {
    return new LootConfig(worldLootEnabled, updated, lockLootEnabled, pickLootEnabled);
  }

  public LootConfig withLockLootEnabled(final boolean updated) {
    return new LootConfig(worldLootEnabled, worldLootWeight, updated, pickLootEnabled);
  }

  public LootConfig withPickLootEnabled(final boolean updated) {
    return new LootConfig(worldLootEnabled, worldLootWeight, lockLootEnabled, updated);
  }
}
