package com.grahambartley.moredoors.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GroundKindTest {

  @ParameterizedTest
  @CsvSource({"70,73,false,FLAT", "70,74,false,SLOPED", "70,71,true,SHORE", "50,90,true,SHORE"})
  void readsTheGround(
      final int lowest, final int highest, final boolean water, final GroundKind kind) {
    assertEquals(kind, GroundKind.of(lowest, highest, water));
  }
}
