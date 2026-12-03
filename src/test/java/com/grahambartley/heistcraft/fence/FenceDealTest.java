package com.grahambartley.heistcraft.fence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.VaultType;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FenceDealTest {

  private static final int TO_APPRENTICE = 10;

  @ParameterizedTest
  @CsvSource({"1,2", "2,10", "3,20", "4,30", "5,30"})
  @DisplayName("a sale teaches the Fence by its level, as a villager trade does")
  void xpByLevel(final int level, final int xp) {
    assertEquals(xp, FenceDeal.of(level, FenceGood.ROPE_CUTTERS, 8, 4).merchantXp());
    assertEquals(xp, FenceDeal.survey(level, VaultType.BANK, 30).merchantXp());
  }

  @ParameterizedTest
  @CsvSource({"1,8", "64,1", "3,200"})
  @DisplayName("the price of a sale does not change what it teaches")
  void xpIgnoresPrice(final int emeralds, final int scaled) {
    final FenceDeal deal = FenceDeal.of(2, FenceGood.STEEL_PICK, emeralds, 2);
    assertEquals(10, deal.merchantXp());
    assertEquals(10, deal.priced(scaled).merchantXp());
  }

  @ParameterizedTest
  @CsvSource({"1", "3", "5"})
  @DisplayName("laundering teaches nothing, so washing a haul never levels the Fence")
  void launderingTeachesNothing(final int level) {
    assertEquals(0, FenceDeal.of(level, FenceGood.LAUNDERED_EMERALDS, 3, 32).merchantXp());
  }

  @Test
  @DisplayName("a deal keeps what it was built with, and a survey sells two maps")
  void fields() {
    final FenceDeal survey = FenceDeal.survey(2, VaultType.BANK, 30);
    assertEquals(Optional.of(VaultType.BANK), survey.survey());
    assertEquals(FenceGood.SURVEY_MAP, survey.good());
    assertEquals(2, survey.stock());
    assertEquals(45, survey.priced(45).emeralds());
  }

  @Test
  @DisplayName("a Novice reaches Apprentice only by buying gear for the next vault")
  void noviceNeedsGearToLevel() {
    final List<FenceDeal> novice =
        FencePlan.deals(1, VaultConfig.DEFAULT.withVaultsEnabled(true), FenceConfig.DEFAULT);
    final int everySale = novice.stream().mapToInt(deal -> deal.merchantXp() * deal.stock()).sum();
    assertTrue(everySale >= TO_APPRENTICE);
    assertTrue(novice.stream().mapToInt(FenceDeal::merchantXp).max().orElse(0) < TO_APPRENTICE);
  }
}
