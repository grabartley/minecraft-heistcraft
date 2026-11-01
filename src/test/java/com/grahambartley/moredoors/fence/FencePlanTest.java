package com.grahambartley.moredoors.fence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.config.FenceConfig;
import com.grahambartley.moredoors.config.VaultConfig;
import com.grahambartley.moredoors.vault.VaultType;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FencePlanTest {

  private static final VaultConfig ON = VaultConfig.DEFAULT.withVaultsEnabled(true);

  private static List<FenceGood> goods(final int level, final VaultConfig vaults) {
    return FencePlan.deals(level, vaults, FenceConfig.DEFAULT).stream()
        .map(FenceDeal::good)
        .toList();
  }

  @ParameterizedTest
  @CsvSource({"1,4", "2,6", "3,10", "4,12", "5,14"})
  @DisplayName("each level adds to what a Fence sells")
  void levelsAdd(final int level, final int deals) {
    assertEquals(deals, goods(level, ON).size());
  }

  @Test
  @DisplayName("a Fence sells nothing with vaults off")
  void vaultsOff() {
    assertTrue(goods(5, VaultConfig.DEFAULT).isEmpty());
  }

  @Test
  @DisplayName("a Fence sells nothing while the Fence is off")
  void fenceOff() {
    assertTrue(FencePlan.deals(5, ON, FenceConfig.DEFAULT.withFenceEnabled(false)).isEmpty());
  }

  @Test
  @DisplayName("no drill is sold while drills are off")
  void drillOff() {
    assertFalse(goods(5, ON.withDrillEnabled(false)).contains(FenceGood.THERMAL_DRILL));
  }

  @Test
  @DisplayName("no laundering with the stolen rule off")
  void noLaundering() {
    assertTrue(
        FencePlan.deals(1, ON, FenceConfig.DEFAULT.withStolenOnly(false)).stream()
            .noneMatch(deal -> deal.good() == FenceGood.LAUNDERED_EMERALDS));
  }

  @Test
  @DisplayName("prices scale, never leave one slot, and leave the laundering rate alone")
  void pricesScale() {
    final List<FenceDeal> dear =
        FencePlan.deals(5, ON, FenceConfig.DEFAULT.withFencePriceScale(400));
    assertTrue(
        dear.stream().allMatch(deal -> deal.emeralds() <= FencePlan.MOST_EMERALDS_IN_A_SLOT));
    assertEquals(FencePlan.STOLEN_PER_LAUNDERED_EMERALD, dear.get(0).emeralds());
  }

  @Test
  @DisplayName("the Bank map comes before the Deep Reserve map, and that before the Treasury")
  void mapsClimb() {
    final List<VaultType> maps =
        FencePlan.deals(5, ON, FenceConfig.DEFAULT).stream()
            .flatMap(deal -> deal.survey().stream())
            .toList();
    assertEquals(
        List.of(
            VaultType.CUSTOMS_HOUSE,
            VaultType.MINT,
            VaultType.BANK,
            VaultType.DEEP_RESERVE,
            VaultType.BLACK_TREASURY),
        maps);
  }
}
