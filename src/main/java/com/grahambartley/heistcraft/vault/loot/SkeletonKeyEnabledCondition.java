package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.mojang.serialization.MapCodec;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.condition.LootConditionType;
import net.minecraft.loot.context.LootContext;

public record SkeletonKeyEnabledCondition() implements LootCondition {

  public static final MapCodec<SkeletonKeyEnabledCondition> CODEC =
      MapCodec.unit(new SkeletonKeyEnabledCondition());

  @Override
  public LootConditionType getType() {
    return VaultLootTypes.SKELETON_KEY_ENABLED;
  }

  @Override
  public boolean test(final LootContext context) {
    return ServerConfigHolder.current().vaults().skeletonKeyEnabled();
  }
}
