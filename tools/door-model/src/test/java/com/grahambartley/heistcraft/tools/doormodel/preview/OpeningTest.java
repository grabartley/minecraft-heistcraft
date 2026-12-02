package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OpeningTest {

  @ParameterizedTest
  @CsvSource({"1,0", "2,1", "3,2", "4,2", "5,3"})
  void theUpperLeafStartsAboveTheLowerHalf(final int height, final int upper) {
    assertEquals(upper, Opening.upperFrom(height));
  }

  @ParameterizedTest
  @CsvSource({
    "CLOSED,0,false",
    "CLOSED,3,false",
    "OPEN,0,true",
    "OPEN,3,true",
    "UPPER,1,false",
    "UPPER,2,true",
    "UPPER,3,true"
  })
  void opensTheRowsItCovers(final Opening opening, final int row, final boolean open) {
    assertEquals(open, opening.open(row, 4));
  }
}
