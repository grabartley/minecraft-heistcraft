package com.grahambartley.moredoors.vault.deed;

import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.VaultConfig;
import com.grahambartley.moredoors.vault.loot.BoxAtOrigin;
import com.grahambartley.moredoors.vault.loot.VaultLootTypes;
import com.mojang.serialization.MapCodec;
import java.util.Set;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.condition.LootConditionType;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameter;
import net.minecraft.loot.context.LootContextParameters;

public record DeedRollCondition() implements LootCondition {

  public static final MapCodec<DeedRollCondition> CODEC = MapCodec.unit(new DeedRollCondition());

  @Override
  public LootConditionType getType() {
    return VaultLootTypes.DEED_ROLL;
  }

  @Override
  public Set<LootContextParameter<?>> getRequiredParameters() {
    return Set.of(LootContextParameters.ORIGIN);
  }

  @Override
  public boolean test(final LootContext context) {
    final VaultConfig config = ServerConfigHolder.current().vaults();
    return BoxAtOrigin.isTopPrize(context)
        && BoxAtOrigin.siteOf(context).isPresent()
        && DeedRules.rolled(
            config.deedsEnabled(), config.deedChance(), context.getRandom().nextFloat());
  }
}
