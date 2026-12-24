package com.grahambartley.heistcraft.hearing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VillagerCoverTest {

  @Test
  @DisplayName("a villager looks 32 blocks for a bed, and runs up to 16 blocks when there is none")
  void distances() {
    assertEquals(32, VillagerCover.BED_WITHIN);
    assertEquals(16, VillagerCover.RUNS_ACROSS);
    assertEquals(7, VillagerCover.RUNS_UP);
    assertEquals(0.7f, VillagerCover.RUN_SPEED);
  }

  @Test
  @DisplayName("a villager hides for as long as after a raid bell, 15 seconds")
  void hidesAsLongAsAfterABell() {
    assertEquals(15 * 20, VillagerCover.HIDES_TICKS);
  }
}
