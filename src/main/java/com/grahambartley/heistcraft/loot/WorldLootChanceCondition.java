package com.grahambartley.heistcraft.loot;

import com.grahambartley.heistcraft.config.LootConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.condition.LootConditionType;
import net.minecraft.loot.context.LootContext;

public record WorldLootChanceCondition(float chance) implements LootCondition {

  public static final MapCodec<WorldLootChanceCondition> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(Codec.FLOAT.fieldOf("chance").forGetter(WorldLootChanceCondition::chance))
                  .apply(instance, WorldLootChanceCondition::new));

  private static final float WHOLE_WEIGHT = 100.0f;

  public static float chanceUnder(final LootConfig loot, final float chance) {
    return loot.worldLootEnabled() ? chance * loot.worldLootWeight() / WHOLE_WEIGHT : 0.0f;
  }

  @Override
  public LootConditionType getType() {
    return ModLootConditions.WORLD_LOOT_CHANCE;
  }

  @Override
  public boolean test(final LootContext context) {
    return context.getRandom().nextFloat()
        < chanceUnder(ServerConfigHolder.current().loot(), chance);
  }
}
