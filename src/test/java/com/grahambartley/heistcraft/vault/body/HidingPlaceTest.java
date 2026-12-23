package com.grahambartley.heistcraft.vault.body;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HidingPlaceTest {

  @ParameterizedTest
  @CsvSource({
    "1,0,false",
    "3,0,false",
    "4,0,true",
    "6,0,true",
    "1,1,false",
    "3,1,false",
    "1,2,true",
    "0,9,true"
  })
  void hidesBehindFourSidesOrUnderTwoBlocksOfWater(
      final int closedSides, final int waterDepth, final boolean hidden) {
    assertEquals(hidden, HidingPlace.hides(closedSides, waterDepth));
  }
}
