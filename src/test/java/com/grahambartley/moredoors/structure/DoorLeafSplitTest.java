package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DoorLeafSplitTest {

  private static List<Arguments> widths() {
    return List.of(
        Arguments.of(1, 1, false),
        Arguments.of(2, 1, true),
        Arguments.of(3, 2, true),
        Arguments.of(4, 2, true),
        Arguments.of(5, 3, true));
  }

  @ParameterizedTest(name = "width {0} splits {1} and {2}")
  @MethodSource("widths")
  @DisplayName("a split puts any odd column on the hinge side")
  void aSplitPutsTheOddColumnOnTheHingeSide(
      final int width, final int expectedLeft, final boolean expectedDouble) {
    final int left = DoorLeafSplit.leftLeafWidth(width, true);

    assertEquals(expectedLeft, left, "left leaf width for " + width);
    assertEquals(width - expectedLeft, width - left, "right leaf width for " + width);
    assertTrue(left >= width - left, "the hinge side is never the narrower leaf");
  }

  @ParameterizedTest(name = "width {0}")
  @MethodSource("widths")
  @DisplayName("splitting turned off yields one leaf at every width")
  void splittingTurnedOffYieldsOneLeaf(
      final int width, final int expectedLeft, final boolean expectedDouble) {
    assertEquals(width, DoorLeafSplit.leftLeafWidth(width, false));
    assertFalse(DoorLeafSplit.isDouble(width, width));
  }

  @ParameterizedTest(name = "width {0} is double: {2}")
  @MethodSource("widths")
  @DisplayName("only a split wider than one column counts as a double door")
  void onlyASplitWiderThanOneColumnIsADoubleDoor(
      final int width, final int expectedLeft, final boolean expectedDouble) {
    assertEquals(
        expectedDouble, DoorLeafSplit.isDouble(width, DoorLeafSplit.leftLeafWidth(width, true)));
  }
}
