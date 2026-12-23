package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameter;
import net.minecraft.loot.provider.number.LootNumberProvider;
import net.minecraft.loot.provider.number.LootNumberProviderType;
import net.minecraft.loot.provider.number.LootNumberProviderTypes;

public record ScaledRolls(LootNumberProvider rolls) implements LootNumberProvider {

  public static final MapCodec<ScaledRolls> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      LootNumberProviderTypes.CODEC.fieldOf("rolls").forGetter(ScaledRolls::rolls))
                  .apply(instance, ScaledRolls::new));

  @Override
  public float nextFloat(final LootContext context) {
    return VaultLootContexts.shared(
        context,
        LootRollScale.scaled(
            rolls.nextFloat(context),
            ServerConfigHolder.current().vaults().vaultLootScale(),
            context.getRandom().nextFloat()));
  }

  @Override
  public LootNumberProviderType getType() {
    return VaultLootTypes.SCALED_ROLLS;
  }

  @Override
  public Set<LootContextParameter<?>> getRequiredParameters() {
    return rolls.getRequiredParameters();
  }
}
