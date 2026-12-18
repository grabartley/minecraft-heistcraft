package com.grahambartley.heistcraft.fence;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.VaultType;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.registry.RegistryKey;

public final class FencePlan {

  public static final int STOLEN_PER_LAUNDERED_EMERALD = 3;
  public static final int MOST_EMERALDS_IN_A_SLOT = 64;

  private static final int WHOLE_PERCENT = 100;
  private static final int LAUNDERING_STOCK = 32;
  private static final int GEAR_PRICE_NOVICE = 4;
  private static final int GEAR_PRICE = 6;
  private static final int GEAR_STOCK = 4;

  private static final List<FenceDeal> GOODS =
      List.of(
          FenceDeal.of(
              1, FenceGood.LAUNDERED_EMERALDS, STOLEN_PER_LAUNDERED_EMERALD, LAUNDERING_STOCK),
          FenceDeal.of(1, FenceGood.ROPE_CUTTERS, 8, 4),
          FenceDeal.of(1, FenceGood.HEIST_MASK, GEAR_PRICE_NOVICE, GEAR_STOCK),
          FenceDeal.of(1, FenceGood.CROWBAR, GEAR_PRICE_NOVICE, GEAR_STOCK),
          FenceDeal.pack(1, FenceGood.NOISEMAKER, 4, GEAR_PRICE_NOVICE, GEAR_STOCK),
          FenceDeal.of(2, FenceGood.GRAPPLING_HOOK, GEAR_PRICE, GEAR_STOCK),
          FenceDeal.of(2, FenceGood.CHEST_RIG, GEAR_PRICE, GEAR_STOCK),
          FenceDeal.of(2, FenceGood.SADDLEBAGS, GEAR_PRICE, GEAR_STOCK),
          FenceDeal.of(2, FenceGood.WAX_TABLET, GEAR_PRICE, GEAR_STOCK),
          FenceDeal.of(3, FenceGood.BREACHING_CHARGE, GEAR_PRICE, GEAR_STOCK),
          FenceDeal.pack(3, FenceGood.CALTROPS, 8, GEAR_PRICE, GEAR_STOCK),
          FenceDeal.of(3, FenceGood.WIRE_KIT, GEAR_PRICE, GEAR_STOCK),
          FenceDeal.of(2, FenceGood.STEEL_PICK, 28, 2),
          FenceDeal.of(3, FenceGood.MASTER_PICK, 50, 2),
          FenceDeal.of(3, FenceGood.THERMAL_DRILL, 48, 2),
          FenceDeal.of(3, FenceGood.LOCK_OIL, 20, 4),
          FenceDeal.of(4, FenceGood.SOFT_BOOTS, 40, 1),
          FenceDeal.of(4, FenceGood.MANACLES, 30, 4),
          FenceDeal.of(5, FenceGood.SIGNET, 64, 1));

  private FencePlan() {}

  public static List<FenceDeal> deals(
      final int level,
      final VaultConfig vaults,
      final FenceConfig fence,
      final Map<RegistryKey<VaultType>, VaultType> types) {
    final boolean stolenMoneyHolds = stolenMoneyRuleHolds(vaults, fence);
    return Stream.concat(GOODS.stream(), surveys(vaults, types))
        .sorted(Comparator.comparingInt(FenceDeal::level))
        .filter(deal -> deal.level() <= level)
        .filter(deal -> deal.good() != FenceGood.THERMAL_DRILL || sellsDrills(vaults))
        .filter(deal -> deal.good() != FenceGood.LAUNDERED_EMERALDS || stolenMoneyHolds)
        .map(deal -> scaled(deal, fence.fencePriceScale()))
        .toList();
  }

  private static Stream<FenceDeal> surveys(
      final VaultConfig vaults, final Map<RegistryKey<VaultType>, VaultType> types) {
    return types.entrySet().stream()
        .filter(type -> type.getValue().generates(vaults))
        .flatMap(
            type ->
                type.getValue().survey().fence().stream()
                    .map(sold -> FenceDeal.survey(sold.level(), type.getKey(), sold.emeralds())))
        .sorted(
            Comparator.comparingInt(FenceDeal::emeralds)
                .thenComparing(deal -> deal.survey().orElseThrow().getValue()));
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
