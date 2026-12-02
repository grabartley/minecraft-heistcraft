package com.grahambartley.heistcraft.loot;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.loot.condition.LootConditionType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModLootConditions {

  public static final LootConditionType WORLD_LOOT_CHANCE =
      new LootConditionType(WorldLootChanceCondition.CODEC);
  public static final LootConditionType WORLD_LOOT_KIND =
      new LootConditionType(WorldLootKindCondition.CODEC);

  private ModLootConditions() {}

  public static void register() {
    register("world_loot_chance", WORLD_LOOT_CHANCE);
    register("world_loot_kind", WORLD_LOOT_KIND);
  }

  private static void register(final String name, final LootConditionType type) {
    Registry.register(Registries.LOOT_CONDITION_TYPE, Identifier.of(HeistCraft.MOD_ID, name), type);
  }
}
