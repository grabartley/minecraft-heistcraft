package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CellNamesTest {

  @ParameterizedTest
  @CsvSource({"0, 1, only", "0, 3, first", "1, 3, inner", "2, 3, last", "1, 2, last"})
  void namesColumns(final int local, final int width, final String expected) {
    assertEquals(expected, CellNames.column(local, width));
  }

  @ParameterizedTest
  @CsvSource({"0, 3, bottom", "1, 3, middle", "2, 3, top", "0, 1, bottom"})
  void namesSegments(final int row, final int height, final String expected) {
    assertEquals(expected, CellNames.segment(row, height));
  }
}
