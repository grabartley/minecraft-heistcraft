package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorBoundsTest {

  @Test
  @DisplayName("the floors are physical minimums a door cannot go below")
  void theFloorsArePhysical() {
    assertEquals(2, DoorBounds.LOWEST_HEIGHT);
    assertEquals(1, DoorBounds.NARROWEST_WIDTH);
  }

  @ParameterizedTest
  @CsvSource({"2,5,1,5", "3,3,2,2", "2,40,1,64", "5,5,5,5"})
  @DisplayName("a coherent set of bounds has no violation and survives clamping unchanged")
  void coherentBoundsAreLeftAlone(
      final int minHeight, final int maxHeight, final int minWidth, final int maxWidth) {
    final DoorBounds bounds = new DoorBounds(minHeight, maxHeight, minWidth, maxWidth);

    assertEquals(Optional.empty(), bounds.violation());
    assertEquals(bounds, bounds.clamped());
  }

  @ParameterizedTest
  @CsvSource({
    "1,5,1,5,HEIGHT_BELOW_FLOOR",
    "0,5,1,5,HEIGHT_BELOW_FLOOR",
    "-7,5,1,5,HEIGHT_BELOW_FLOOR",
    "2,1,1,5,HEIGHT_BELOW_FLOOR",
    "2,5,0,5,WIDTH_BELOW_FLOOR",
    "2,5,1,0,WIDTH_BELOW_FLOOR",
    "6,5,1,5,MIN_HEIGHT_ABOVE_MAX_HEIGHT",
    "5,2,1,5,MIN_HEIGHT_ABOVE_MAX_HEIGHT",
    "2,5,6,5,MIN_WIDTH_ABOVE_MAX_WIDTH",
    "2,5,5,1,MIN_WIDTH_ABOVE_MAX_WIDTH"
  })
  @DisplayName("an incoherent set of bounds names the rule it breaks")
  void incoherentBoundsNameTheirViolation(
      final int minHeight,
      final int maxHeight,
      final int minWidth,
      final int maxWidth,
      final BoundsViolation expected) {
    assertEquals(
        Optional.of(expected),
        new DoorBounds(minHeight, maxHeight, minWidth, maxWidth).violation());
  }

  @ParameterizedTest
  @CsvSource({
    "2,5,1,5",
    "1,5,1,5",
    "6,5,1,5",
    "2,5,6,5",
    "-99,-99,-99,-99",
    "99,2,99,1",
    "0,0,0,0",
    "2147483647,2147483647,2147483647,2147483647"
  })
  @DisplayName("clamping always produces bounds with no violation left in them")
  void clampingAlwaysProducesCoherentBounds(
      final int minHeight, final int maxHeight, final int minWidth, final int maxWidth) {
    final DoorBounds clamped = new DoorBounds(minHeight, maxHeight, minWidth, maxWidth).clamped();

    assertEquals(Optional.empty(), clamped.violation());
    assertEquals(clamped, clamped.clamped());
  }

  @ParameterizedTest
  @CsvSource({"2,5,1,5", "1,5,1,5", "6,5,1,5", "2,5,6,5", "2,1,1,5", "-99,-99,-99,-99", "5,2,5,1"})
  @DisplayName("bounds are free of violations exactly when clamping would not change them")
  void aViolationIsTheSameQuestionAsWhetherClampingWouldMoveAnything(
      final int minHeight, final int maxHeight, final int minWidth, final int maxWidth) {
    final DoorBounds bounds = new DoorBounds(minHeight, maxHeight, minWidth, maxWidth);

    assertEquals(bounds.violation().isEmpty(), bounds.equals(bounds.clamped()));
  }

  @Test
  @DisplayName("a minimum above its maximum is reconciled downward rather than upward")
  void reconciliationComesDownToTheMaximum() {
    final DoorBounds clamped = new DoorBounds(5, 3, 4, 2).clamped();

    assertEquals(3, clamped.minHeight());
    assertEquals(3, clamped.maxHeight());
    assertEquals(2, clamped.minWidth());
    assertEquals(2, clamped.maxWidth());
  }

  @Test
  @DisplayName("nothing above the floors is capped")
  void nothingAboveTheFloorsIsCapped() {
    final DoorBounds clamped = new DoorBounds(2, 40, 1, 64).clamped();

    assertTrue(clamped.maxHeight() == 40, "a configured height is not capped");
    assertTrue(clamped.maxWidth() == 64, "a configured width is not capped");
  }
}
