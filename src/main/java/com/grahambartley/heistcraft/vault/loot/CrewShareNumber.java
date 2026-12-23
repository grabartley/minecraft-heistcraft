package com.grahambartley.heistcraft.vault.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameter;
import net.minecraft.loot.provider.number.LootNumberProvider;
import net.minecraft.loot.provider.number.LootNumberProviderType;
import net.minecraft.loot.provider.number.LootNumberProviderTypes;

public record CrewShareNumber(LootNumberProvider value) implements LootNumberProvider {

  public static final MapCodec<CrewShareNumber> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      LootNumberProviderTypes.CODEC
                          .fieldOf("value")
                          .forGetter(CrewShareNumber::value))
                  .apply(instance, CrewShareNumber::new));

  @Override
  public int nextInt(final LootContext context) {
    return VaultLootContexts.shared(context, value.nextInt(context));
  }

  @Override
  public float nextFloat(final LootContext context) {
    return VaultLootContexts.shared(context, 1) * value.nextFloat(context);
  }

  @Override
  public LootNumberProviderType getType() {
    return VaultLootTypes.CREW_SHARE;
  }

  @Override
  public Set<LootContextParameter<?>> getRequiredParameters() {
    return value.getRequiredParameters();
  }
}
