package com.grahambartley.heistcraft.fence;

import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.kit.gear.GearSale;
import java.util.Optional;
import net.minecraft.registry.RegistryKey;

public record FenceDeal(
    int level,
    FenceGood good,
    Optional<RegistryKey<VaultType>> survey,
    Optional<GearSale> gear,
    int emeralds,
    int count,
    int stock,
    int xp) {

  private static final int[] XP_TO_NEXT_LEVEL = {10, 60, 80, 100, 100};
  private static final int[] TWO_RAIDS_PAY = {34, 60, 60, 60, 60};

  static FenceDeal of(final int level, final FenceGood good, final int emeralds, final int stock) {
    return pack(level, good, 1, emeralds, stock);
  }

  static FenceDeal pack(
      final int level, final FenceGood good, final int count, final int emeralds, final int stock) {
    return new FenceDeal(
        level,
        good,
        Optional.empty(),
        Optional.empty(),
        emeralds,
        count,
        stock,
        taught(level, good, emeralds));
  }

  static FenceDeal gear(final GearSale sale) {
    return new FenceDeal(
        sale.fenceLevel(),
        FenceGood.HEIST_GEAR,
        Optional.empty(),
        Optional.of(sale),
        sale.emeralds(),
        sale.count(),
        GearSale.STOCK,
        taught(sale.fenceLevel(), FenceGood.HEIST_GEAR, sale.emeralds()));
  }

  static FenceDeal survey(final int level, final RegistryKey<VaultType> type, final int emeralds) {
    return new FenceDeal(
        level,
        FenceGood.SURVEY_MAP,
        Optional.of(type),
        Optional.empty(),
        emeralds,
        1,
        2,
        taught(level, FenceGood.SURVEY_MAP, emeralds));
  }

  static int taught(final int level, final FenceGood good, final int emeralds) {
    return good == FenceGood.LAUNDERED_EMERALDS || good == FenceGood.WANTED_NOTICE
        ? 0
        : Math.ceilDiv(emeralds * XP_TO_NEXT_LEVEL[level - 1], TWO_RAIDS_PAY[level - 1]);
  }

  FenceDeal priced(final int scaled) {
    return new FenceDeal(level, good, survey, gear, scaled, count, stock, xp);
  }
}
