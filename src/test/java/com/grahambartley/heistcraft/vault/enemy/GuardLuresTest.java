package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuardLuresTest {

  @ParameterizedTest
  @CsvSource({"1000,1000,false", "1000,1599,false", "1000,1600,false", "1000,1601,true"})
  @DisplayName("a guard forgets a noisemaker 30 seconds after hearing it")
  void forgetsAfterThirtySeconds(final long heardAt, final long now, final boolean forgotten) {
    assertEquals(forgotten, GuardLures.forgotten(heardAt, now));
  }
}
