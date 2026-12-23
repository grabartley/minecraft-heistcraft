package com.grahambartley.heistcraft.vault.body;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BloodTracesTest {

  @ParameterizedTest
  @CsvSource({"500,500,true", "500,1699,true", "500,1700,false", "500,9000,false"})
  void bloodIsFreshForSixtySeconds(final long spilledAt, final long now, final boolean fresh) {
    assertEquals(fresh, BloodTraces.fresh(spilledAt, now));
  }
}
