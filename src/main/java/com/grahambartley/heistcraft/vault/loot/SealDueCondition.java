package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.mojang.serialization.MapCodec;
import java.util.Set;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.condition.LootConditionType;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameter;
import net.minecraft.loot.context.LootContextParameters;

public record SealDueCondition() implements LootCondition {

  public static final MapCodec<SealDueCondition> CODEC = MapCodec.unit(new SealDueCondition());

  @Override
  public LootConditionType getType() {
    return VaultLootTypes.SEAL_DUE;
  }

  @Override
  public Set<LootContextParameter<?>> getRequiredParameters() {
    return Set.of(LootContextParameters.ORIGIN);
  }

  @Override
  public boolean test(final LootContext context) {
    final boolean deepReserveEnabled = ServerConfigHolder.current().vaults().deepReserveEnabled();
    return BoxAtOrigin.isTopPrize(context)
        && BoxAtOrigin.siteOf(context)
            .filter(site -> SealRules.due(site.type(), deepReserveEnabled))
            .isPresent();
  }
}
