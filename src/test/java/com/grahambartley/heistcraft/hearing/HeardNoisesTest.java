package com.grahambartley.heistcraft.hearing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeardNoisesTest {

  @ParameterizedTest
  @CsvSource({"1000,1000,false", "1000,1599,false", "1000,1600,false", "1000,1601,true"})
  @DisplayName("a guard forgets a noise 30 seconds after hearing it")
  void guardsForgetAfterThirtySeconds(final long heardAt, final long now, final boolean forgotten) {
    assertEquals(forgotten, HeardNoises.forgotten(heardAt, now, HeardNoises.GUARD_REMEMBERS_TICKS));
  }

  @Test
  @DisplayName("anything else remembers a shot for two minutes")
  void othersRememberForTwoMinutes() {
    assertEquals(2 * 60 * 20, HeardNoises.OTHERS_REMEMBER_TICKS);
  }
}
