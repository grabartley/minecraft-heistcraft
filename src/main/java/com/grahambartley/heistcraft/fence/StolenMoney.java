package com.grahambartley.heistcraft.fence;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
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
    return wanted.toChanges().get(VaultItems.stolen()) != null;
  }

  public static TradedItem price(
      final ItemConvertible item, final int count, final boolean stolenOnly) {
    final TradedItem plain = new TradedItem(item, count);
    return stolenOnly
        ? plain.withComponents(wanted -> wanted.add(VaultItems.stolen(), Unit.INSTANCE))
        : plain;
  }
}
