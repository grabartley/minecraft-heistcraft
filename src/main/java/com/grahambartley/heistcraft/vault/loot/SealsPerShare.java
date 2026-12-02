package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.mojang.serialization.MapCodec;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.provider.number.LootNumberProvider;
import net.minecraft.loot.provider.number.LootNumberProviderType;

public record SealsPerShare() implements LootNumberProvider {

  public static final MapCodec<SealsPerShare> CODEC = MapCodec.unit(new SealsPerShare());

  @Override
  public float nextFloat(final LootContext context) {
    return ServerConfigHolder.current().vaults().sealsPerReserve();
  }

  @Override
  public LootNumberProviderType getType() {
    return VaultLootTypes.SEALS_PER_SHARE;
  }
}
