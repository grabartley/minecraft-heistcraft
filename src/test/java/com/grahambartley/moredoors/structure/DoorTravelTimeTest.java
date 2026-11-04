package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorTravelTimeTest {

  @ParameterizedTest
  @CsvSource({"1, 1, 6", "1, 2, 7", "2, 2, 10", "2, 3, 11", "3, 3, 14", "5, 5, 22"})
  @DisplayName("a leaf takes longer the wider and taller it is")
  void swingTicksGrowWithSize(final int width, final int height, final int ticks) {
    assertEquals(ticks, DoorTravelTime.swingTicks(width, height));
  }

  @ParameterizedTest
  @CsvSource({"1, 2", "2, 2", "3, 4", "4, 5"})
  @DisplayName("one more block of width slows a leaf more than one more block of height")
  void widthWeighsMoreThanHeight(final int width, final int height) {
    final int wider = DoorTravelTime.swingTicks(width + 1, height);
    final int taller = DoorTravelTime.swingTicks(width, height + 1);
    assertTrue(wider > taller);
    assertTrue(taller > DoorTravelTime.swingTicks(width, height));
  }

  @ParameterizedTest
  @CsvSource({"1, 2, 21", "3, 3, 42", "5, 5, 66"})
  @DisplayName("a heavy door such as the drawbridge is slow, more so the bigger it is")
  void heavyDoorsAreSlower(final int width, final int height, final int ticks) {
    assertEquals(ticks, DoorTravelTime.heavyTicks(width, height));
  }

  @ParameterizedTest
  @CsvSource({"0, 2", "1, 0", "-1, 3"})
  @DisplayName("a leaf smaller than one block is refused")
  void aLeafUnderOneBlockIsRefused(final int width, final int height) {
    assertThrows(IllegalArgumentException.class, () -> DoorTravelTime.swingTicks(width, height));
  }
}
