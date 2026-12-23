package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.VaultType;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameter;
import net.minecraft.loot.provider.number.LootNumberProvider;
import net.minecraft.loot.provider.number.LootNumberProviderType;
import net.minecraft.loot.provider.number.LootNumberProviderTypes;
import net.minecraft.util.math.MathHelper;

public record BoxRollsNumber(LootNumberProvider rolls) implements LootNumberProvider {

  public static final MapCodec<BoxRollsNumber> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      LootNumberProviderTypes.CODEC
                          .fieldOf("rolls")
                          .forGetter(BoxRollsNumber::rolls))
                  .apply(instance, BoxRollsNumber::new));

  @Override
  public float nextFloat(final LootContext context) {
    final VaultType.BoxRolls set = context.get(VaultLootContexts.BOX_ROLLS);
    return set == null
        ? rolls.nextFloat(context)
        : MathHelper.nextFloat(context.getRandom(), set.min(), set.max());
  }

  @Override
  public LootNumberProviderType getType() {
    return VaultLootTypes.BOX_ROLLS;
  }

  @Override
  public Set<LootContextParameter<?>> getRequiredParameters() {
    return rolls.getRequiredParameters();
  }
}
