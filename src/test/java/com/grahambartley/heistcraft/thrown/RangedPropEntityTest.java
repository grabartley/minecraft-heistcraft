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

  @ParameterizedTest(name = "with gravity {0} at speed {1}, stalled is {2}")
  @CsvSource({"0, 3, false", "0, 0.2, false", "0, 0.19, true", "0, 0, true", "0.03, 0.1, false"})
  @DisplayName("a prop that flies level stalls once it has lost its speed")
  void stalled(final double flightGravity, final double speed, final boolean stalled) {
    assertEquals(stalled, RangedPropEntity.stalled(flightGravity, speed));
  }
}
