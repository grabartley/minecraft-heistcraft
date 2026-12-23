package com.grahambartley.heistcraft.vault.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameter;
import net.minecraft.loot.provider.number.LootNumberProvider;
import net.minecraft.loot.provider.number.LootNumberProviderType;
import net.minecraft.loot.provider.number.LootNumberProviderTypes;

public record GetawayRollsNumber(LootNumberProvider rolls) implements LootNumberProvider {

  public static final MapCodec<GetawayRollsNumber> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      LootNumberProviderTypes.CODEC
                          .fieldOf("rolls")
                          .forGetter(GetawayRollsNumber::rolls))
                  .apply(instance, GetawayRollsNumber::new));

  @Override
  public int nextInt(final LootContext context) {
    return rolls.nextInt(context) + extra(context);
  }

  @Override
  public float nextFloat(final LootContext context) {
    return rolls.nextFloat(context) + extra(context);
  }

  private static int extra(final LootContext context) {
    final Integer extra = context.get(VaultLootContexts.EXTRA_GETAWAY_ROLLS);
    return extra == null ? 0 : extra;
  }

  @Override
  public LootNumberProviderType getType() {
    return VaultLootTypes.GETAWAY_ROLLS;
  }

  @Override
  public Set<LootContextParameter<?>> getRequiredParameters() {
    return rolls.getRequiredParameters();
  }
}
