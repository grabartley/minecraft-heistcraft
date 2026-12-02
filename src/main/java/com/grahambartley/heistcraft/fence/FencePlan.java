package com.grahambartley.heistcraft.fence;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.VaultType;
import java.util.List;
import java.util.stream.Stream;

public final class FencePlan {

  public static final int STOLEN_PER_LAUNDERED_EMERALD = 3;
  public static final int MOST_EMERALDS_IN_A_SLOT = 64;

  private static final int WHOLE_PERCENT = 100;
  private static final int LAUNDERING_STOCK = 32;

  private static final List<FenceDeal> SHELF =
      List.of(
          FenceDeal.of(
              1, FenceGood.LAUNDERED_EMERALDS, STOLEN_PER_LAUNDERED_EMERALD, LAUNDERING_STOCK),
          FenceDeal.of(1, FenceGood.ROPE_CUTTERS, 8, 4),
          FenceDeal.survey(1, VaultType.CUSTOMS_HOUSE, 12),
          FenceDeal.survey(1, VaultType.MINT, 14),
          FenceDeal.of(2, FenceGood.STEEL_PICK, 28, 2),
          FenceDeal.survey(2, VaultType.BANK, 30),
          FenceDeal.of(3, FenceGood.MASTER_PICK, 50, 2),
          FenceDeal.of(3, FenceGood.THERMAL_DRILL, 48, 2),
          FenceDeal.of(3, FenceGood.LOCK_OIL, 20, 4),
          FenceDeal.survey(3, VaultType.DEEP_RESERVE, 44),
          FenceDeal.of(4, FenceGood.SOFT_BOOTS, 40, 1),
          FenceDeal.of(4, FenceGood.MANACLES, 30, 4),
          FenceDeal.survey(5, VaultType.BLACK_TREASURY, 60),
          FenceDeal.of(5, FenceGood.SIGNET, 64, 1));

  private FencePlan() {}

  public static List<FenceDeal> deals(
      final int level, final VaultConfig vaults, final FenceConfig fence) {
    final boolean stolenMoneyHolds = stolenMoneyRuleHolds(vaults, fence);
    return SHELF.stream()
        .filter(deal -> deal.level() <= level)
        .filter(deal -> deal.good() != FenceGood.THERMAL_DRILL || sellsDrills(vaults))
        .filter(deal -> deal.good() != FenceGood.LAUNDERED_EMERALDS || stolenMoneyHolds)
        .filter(deal -> deal.survey().map(type -> type.generates(vaults)).orElse(true))
        .flatMap(deal -> Stream.of(scaled(deal, fence.fencePriceScale())))
        .toList();
  }

  public static boolean stolenMoneyRuleHolds(final VaultConfig vaults, final FenceConfig fence) {
    return vaults.vaultsEnabled() && fence.refusesStolenElsewhere();
  }

  private static boolean sellsDrills(final VaultConfig vaults) {
    return vaults.vaultsEnabled() && vaults.drillEnabled();
  }

  private static FenceDeal scaled(final FenceDeal deal, final int percent) {
    if (deal.good() == FenceGood.LAUNDERED_EMERALDS) {
      return deal;
    }
    final int price = Math.ceilDiv(deal.emeralds() * percent, WHOLE_PERCENT);
    return deal.priced(Math.clamp(price, 1, MOST_EMERALDS_IN_A_SLOT));
  }
}
