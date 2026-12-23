package com.grahambartley.heistcraft.thrown;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RangedPropEntityTest {

  @ParameterizedTest(name = "with a range of {0}, after {1} blocks, {2} are left")
  @CsvSource({"20, 0, 20", "20, 2, 18", "20, 19.5, 0.5", "20, 20, 0", "24, 35, 0"})
  @DisplayName("a thrown prop flies to its range and no further")
  void rangeLeft(final double range, final double flown, final double left) {
    assertEquals(left, RangedPropEntity.rangeLeft(range, flown));
  }
}
