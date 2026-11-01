package com.grahambartley.moredoors.fence;

import com.grahambartley.moredoors.config.FenceConfig;
import com.grahambartley.moredoors.config.VaultConfig;
import com.grahambartley.moredoors.vault.loot.VaultItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.predicate.ComponentPredicate;
import net.minecraft.util.Unit;
import net.minecraft.village.TradedItem;

public final class StolenMoney {

  private StolenMoney() {}

  public static boolean isRefused(
      final boolean stamped,
      final boolean asksForStolen,
      final VaultConfig vaults,
      final FenceConfig fence) {
    return stamped && !asksForStolen && FencePlan.stolenMoneyRuleHolds(vaults, fence);
  }

  public static boolean asksForStolen(final ComponentPredicate wanted) {
    return !wanted.equals(ComponentPredicate.EMPTY);
  }

  public static TradedItem price(
      final ItemConvertible item, final int count, final boolean stolenOnly) {
    final TradedItem plain = new TradedItem((Item) item.asItem(), count);
    return stolenOnly
        ? plain.withComponents(wanted -> wanted.add(VaultItems.stolen(), Unit.INSTANCE))
        : plain;
  }
}
