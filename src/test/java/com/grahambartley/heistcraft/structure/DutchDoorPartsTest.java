package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DutchDoorPartsTest {

  private static Stream<Arguments> heights() {
    return Stream.of(
        Arguments.of(2, 1, 1),
        Arguments.of(3, 1, 2),
        Arguments.of(4, 2, 2),
        Arguments.of(5, 2, 3),
        Arguments.of(6, 3, 3));
  }

  @ParameterizedTest(name = "{0} high")
  @MethodSource("heights")
  @DisplayName("the upper part is the top half rounded down, and never less than one block")
  void theUpperPartIsTheTopHalfRoundedDown(
      final int height, final int upperRows, final int firstUpperRow) {
    assertEquals(upperRows, DutchDoorParts.upperRows(height));
    assertEquals(firstUpperRow, DutchDoorParts.firstUpperRow(height));
  }

  @ParameterizedTest(name = "{0} high")
  @MethodSource("heights")
  @DisplayName("every row belongs to exactly the part its height puts it in")
  void everyRowBelongsToOnePart(final int height, final int upperRows, final int firstUpperRow) {
    for (int row = 0; row < height; row++) {
      assertEquals(row >= firstUpperRow, DutchDoorParts.isUpper(row, height), "row " + row);
    }
  }

  @Test
  @DisplayName("a door one block tall cannot be split")
  void aDoorOneBlockTallCannotBeSplit() {
    assertThrows(IllegalArgumentException.class, () -> DutchDoorParts.upperRows(1));
  }
}
