package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DutchSplitTest {

  private static Stream<Arguments> heights() {
    return Stream.of(
        Arguments.of(2, List.of(DutchSplit.BELOW, DutchSplit.ABOVE)),
        Arguments.of(3, List.of(DutchSplit.NONE, DutchSplit.BELOW, DutchSplit.ABOVE)),
        Arguments.of(
            4, List.of(DutchSplit.NONE, DutchSplit.BELOW, DutchSplit.ABOVE, DutchSplit.NONE)),
        Arguments.of(
            5,
            List.of(
                DutchSplit.NONE,
                DutchSplit.NONE,
                DutchSplit.BELOW,
                DutchSplit.ABOVE,
                DutchSplit.NONE)));
  }

  @ParameterizedTest(name = "{0} high")
  @MethodSource("heights")
  @DisplayName("the rails are drawn on the two rows either side of the split, and nowhere else")
  void theRailsSitEitherSideOfTheSplit(final int height, final List<DutchSplit> rows) {
    for (int row = 0; row < height; row++) {
      assertEquals(rows.get(row), DutchSplit.forRow(row, height), "row " + row);
    }
  }
}
