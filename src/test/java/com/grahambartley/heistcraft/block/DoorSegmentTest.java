package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DoorSegmentTest {

  private static List<Arguments> rows() {
    return List.of(
        Arguments.of(0, 2, DoorSegment.BOTTOM),
        Arguments.of(1, 2, DoorSegment.TOP),
        Arguments.of(0, 5, DoorSegment.BOTTOM),
        Arguments.of(1, 5, DoorSegment.MIDDLE),
        Arguments.of(3, 5, DoorSegment.MIDDLE),
        Arguments.of(4, 5, DoorSegment.TOP));
  }

  @ParameterizedTest(name = "row {0} of {1} is {2}")
  @MethodSource("rows")
  @DisplayName("a row resolves to the segment that renders it")
  void aRowResolvesToItsSegment(final int row, final int height, final DoorSegment expected) {
    assertEquals(expected, DoorSegment.forRow(row, height));
  }

  @Test
  @DisplayName("each segment serialises to the name the blockstate variants are keyed on")
  void eachSegmentSerialisesToItsBlockstateName() {
    assertEquals("bottom", DoorSegment.BOTTOM.asString());
    assertEquals("middle", DoorSegment.MIDDLE.asString());
    assertEquals("top", DoorSegment.TOP.asString());
  }
}
