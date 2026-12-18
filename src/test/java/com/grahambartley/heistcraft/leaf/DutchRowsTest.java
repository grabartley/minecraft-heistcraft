package com.grahambartley.heistcraft.leaf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DutchRowsTest {

  @ParameterizedTest(name = "{0} high")
  @CsvSource({"2,1,1", "3,1,2", "4,2,2", "5,2,3", "6,3,3", "9,4,5"})
  @DisplayName("the upper part is the top half rounded down, and never less than one block")
  void theUpperPartIsTheTopHalfRoundedDown(
      final int height, final int upperRows, final int firstUpperRow) {
    assertEquals(upperRows, DutchRows.upperRows(height));
    assertEquals(firstUpperRow, DutchRows.firstUpperRow(height));
  }

  @Test
  @DisplayName("a door one block tall cannot be split")
  void aDoorOneBlockTallCannotBeSplit() {
    assertThrows(IllegalArgumentException.class, () -> DutchRows.firstUpperRow(1));
  }

  @ParameterizedTest(name = "{0} high")
  @CsvSource({"2,1", "3,2", "4,2", "5,3", "6,3"})
  @DisplayName("every row belongs to exactly the part its height puts it in")
  void everyRowBelongsToOnePart(final int height, final int firstUpperRow) {
    for (int row = 0; row < height; row++) {
      assertEquals(row >= firstUpperRow, DutchRows.isUpper(row, height), "row " + row);
    }
  }
}
