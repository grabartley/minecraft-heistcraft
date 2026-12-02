package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShieldArcTest {

  @ParameterizedTest
  @CsvSource({"5,0,true", "3,3,true", "0,5,false", "-5,0,false", "-3,3,false", "0,0,false"})
  void coversTheFrontOnly(final double x, final double z, final boolean expected) {
    assertEquals(expected, ShieldArc.covers(1.0, 0.0, x, z));
  }
}
