package com.grahambartley.moredoors.vault.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.lock.LockMetal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeatSourceTest {

  @Test
  @DisplayName("a harder lock's slip adds more heat")
  void harderLocksSlipHotter() {
    assertTrue(HeatSource.slipHeat(LockMetal.GOLD) < HeatSource.slipHeat(LockMetal.COPPER));
    assertTrue(HeatSource.slipHeat(LockMetal.COPPER) < HeatSource.slipHeat(LockMetal.IRON));
    assertTrue(HeatSource.slipHeat(LockMetal.IRON) < HeatSource.slipHeat(LockMetal.DIAMOND));
  }

  @Test
  @DisplayName("a snapped pick is a bigger jump than any slip")
  void snappedPickOutweighsASlip() {
    for (final LockMetal metal : LockMetal.values()) {
      assertTrue(HeatSource.SNAPPED_PICK.heat() > HeatSource.slipHeat(metal));
    }
  }

  @Test
  @DisplayName("every source is named in English for the heat panel")
  void everySourceHasText() {
    for (final HeatSource source : HeatSource.values()) {
      assertTrue(
          EnglishText.hasTextFor("more-doors.hud.heat.source." + source.key()),
          "No text for " + source);
    }
  }

  @ParameterizedTest
  @CsvSource({"SEEN,15", "TRIPWIRE,12", "LOUD_MOVEMENT,1", "EXTRA_BOX,8"})
  @DisplayName("each source carries its own heat")
  void heats(final HeatSource source, final int heat) {
    assertEquals(heat, source.heat());
  }
}
