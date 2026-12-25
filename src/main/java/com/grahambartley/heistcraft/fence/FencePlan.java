package com.grahambartley.heistcraft.fence;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.kit.gear.GearSale;
import java.util.Arrays;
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
  private static final int CHEAPEST_NOTICE = 8;
  private static final int NOTICE_STOCK = 1;

  private static final List<FenceDeal> GOODS =
      List.of(
          FenceDeal.of(
              1, FenceGood.LAUNDERED_EMERALDS, STOLEN_PER_LAUNDERED_EMERALD, LAUNDERING_STOCK),
          FenceDeal.of(1, FenceGood.ROPE_CUTTERS, 8, 4),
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
      final GunConfig guns,
      final Map<RegistryKey<VaultType>, VaultType> types,
      final int wantedLevel) {
    final boolean stolenMoneyHolds = stolenMoneyRuleHolds(vaults, fence);
    return Stream.of(GOODS.stream(), notice(wantedLevel), gear(), surveys(vaults, types))
        .flatMap(deals -> deals)
        .sorted(Comparator.comparingInt(FenceDeal::level))
        .filter(deal -> deal.level() <= level)
        .filter(deal -> deal.good() != FenceGood.THERMAL_DRILL || sellsDrills(vaults))
        .filter(deal -> deal.good() != FenceGood.LAUNDERED_EMERALDS || stolenMoneyHolds)
        .filter(deal -> deal.gear().stream().allMatch(gear -> gear.isSold(vaults, guns)))
        .map(deal -> scaled(deal, fence.fencePriceScale()))
        .toList();
  }

  private static Stream<FenceDeal> notice(final int wantedLevel) {
    return wantedLevel == 0
        ? Stream.empty()
        : Stream.of(
            FenceDeal.of(
                1, FenceGood.WANTED_NOTICE, CHEAPEST_NOTICE << (wantedLevel - 1), NOTICE_STOCK));
  }

  private static Stream<FenceDeal> gear() {
    return Arrays.stream(GearSale.values()).map(FenceDeal::gear);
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
