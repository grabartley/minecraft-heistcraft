package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PetFlapTest {

  @ParameterizedTest
  @CsvSource({
    "3,0,1,true",
    "3,0,0,false",
    "3,1,1,false",
    "4,0,2,true",
    "4,0,1,false",
    "1,0,0,true"
  })
  void sitsInTheMiddleColumnOfTheBottomRow(
      final int width, final int row, final int column, final boolean sits) {
    assertEquals(sits, PetFlap.sitsAt(row, column, width));
  }

  @Test
  void startsShutAndSwingsEitherWay() {
    assertEquals(List.of("shut", "forward", "back"), PetFlap.STATES);
  }
}
