package com.grahambartley.heistcraft.loot;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.condition.LootConditionType;
import net.minecraft.loot.context.LootContext;

public record WorldLootKindCondition(WorldLootKind kind) implements LootCondition {

  public static final MapCodec<WorldLootKindCondition> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      WorldLootKind.CODEC.fieldOf("kind").forGetter(WorldLootKindCondition::kind))
                  .apply(instance, WorldLootKindCondition::new));

  @Override
  public LootConditionType getType() {
    return ModLootConditions.WORLD_LOOT_KIND;
  }

  @Override
  public boolean test(final LootContext context) {
    return kind.isEnabledIn(ServerConfigHolder.current().loot());
  }
}
