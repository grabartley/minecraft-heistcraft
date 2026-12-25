package com.grahambartley.heistcraft.fence;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.kit.gear.GearSale;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FenceDealTest {

  private static final VaultConfig VAULTS = VaultConfig.DEFAULT;

  @ParameterizedTest
  @CsvSource({"1,34,10", "2,60,60", "3,60,80", "4,60,100", "1,8,3", "1,12,4", "2,28,28", "3,20,27"})
  @DisplayName("spending what two raids pay teaches the Fence one level")
  void taught(final int level, final int emeralds, final int xp) {
    assertEquals(xp, FenceDeal.taught(level, FenceGood.ROPE_CUTTERS, emeralds));
    assertEquals(xp, FenceDeal.of(level, FenceGood.ROPE_CUTTERS, emeralds, 4).xp());
    assertEquals(xp, FenceDeal.survey(level, VaultTypes.BANK, emeralds).xp());
  }

  @ParameterizedTest
  @CsvSource({"1,8", "64,1", "3,200"})
  @DisplayName("a scaled price does not change what a sale teaches")
  void xpIgnoresPriceScale(final int scaled, final int stock) {
    final FenceDeal deal = FenceDeal.of(2, FenceGood.STEEL_PICK, 28, stock);
    assertEquals(28, deal.priced(scaled).xp());
    assertEquals(scaled, deal.priced(scaled).emeralds());
  }

  @ParameterizedTest
  @CsvSource({"1", "3", "5"})
  @DisplayName("laundering teaches nothing, so washing a haul never levels the Fence")
  void launderingTeachesNothing(final int level) {
    assertEquals(0, FenceDeal.of(level, FenceGood.LAUNDERED_EMERALDS, 3, 32).xp());
  }

  @Test
  @DisplayName("lowering a wanted level is no gear sale, so it teaches nothing")
  void aNoticeTeachesNothing() {
    assertEquals(0, FenceDeal.of(1, FenceGood.WANTED_NOTICE, 32, 1).xp());
  }

  @Test
  @DisplayName("a pack sells several items for one price and keeps its count when the price scales")
  void packKeepsItsCount() {
    final FenceDeal caltrops = FenceDeal.gear(GearSale.CALTROPS);
    assertEquals(8, caltrops.count());
    assertEquals(8, caltrops.priced(12).count());
    assertEquals(FenceDeal.of(3, FenceGood.HEIST_GEAR, 6, 4).xp(), caltrops.xp());
  }

  @Test
  @DisplayName("a plain deal and a survey each sell one item")
  void singleCount() {
    assertEquals(1, FenceDeal.gear(GearSale.CROWBAR).count());
    assertEquals(1, FenceDeal.survey(2, VaultTypes.BANK, 30).count());
  }

  @Test
  @DisplayName("a survey sells two maps")
  void surveyStock() {
    assertEquals(2, FenceDeal.survey(2, VaultTypes.BANK, 30).stock());
  }

  @ParameterizedTest
  @CsvSource({"50", "100", "300"})
  @DisplayName("one Waystation haul cannot take a Novice to Apprentice at any price scale")
  void oneWaystationIsNotEnough(final int priceScale) {
    final int waystationPays = 10;
    final int toApprentice = 10;
    final List<FenceDeal> novice =
        FencePlan.deals(
            1,
            VAULTS,
            with(FenceConfig.FENCE_PRICE_SCALE, priceScale).fence(),
            GunConfig.DEFAULT,
            ShippedVaultTypes.all(),
            0);
    final List<FenceDeal> gear =
        novice.stream().filter(deal -> deal.good() != FenceGood.LAUNDERED_EMERALDS).toList();
    assertEquals(
        0, novice.stream().filter(deal -> !gear.contains(deal)).mapToInt(FenceDeal::xp).sum());
    assertTrue(gear.stream().mapToInt(deal -> deal.xp() * deal.stock()).sum() >= toApprentice);
    if (priceScale >= 100) {
      final int bestXpPerEmerald100 =
          gear.stream().mapToInt(deal -> deal.xp() * 100 / deal.emeralds()).max().orElse(0);
      assertTrue(waystationPays * bestXpPerEmerald100 / 100 < toApprentice);
    }
  }
}
