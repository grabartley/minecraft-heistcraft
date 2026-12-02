package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MultiBlockConfigTest {

  private static MultiBlockConfig bounds(
      final int minHeight, final int maxHeight, final int minWidth, final int maxWidth) {
    return new MultiBlockConfig(minHeight, maxHeight, minWidth, maxWidth, true);
  }

  @Test
  @DisplayName("the defaults span the whole supported range and split wide doors")
  void documentedDefaults() {
    assertEquals(2, MultiBlockConfig.DEFAULT.minDoorHeight());
    assertEquals(5, MultiBlockConfig.DEFAULT.maxDoorHeight());
    assertEquals(1, MultiBlockConfig.DEFAULT.minDoorWidth());
    assertEquals(5, MultiBlockConfig.DEFAULT.maxDoorWidth());
    assertTrue(MultiBlockConfig.DEFAULT.splitWideDoorsIntoDoubleDoors());
  }

  @ParameterizedTest
  @CsvSource({"2,2", "3,3", "5,5", "1,2", "0,2", "-7,2", "99,5"})
  @DisplayName("a minimum height below the floor is raised, and one above the maximum comes down")
  void minimumHeightIsClamped(final int configured, final int expected) {
    assertEquals(expected, bounds(configured, 5, 1, 5).minDoorHeight());
  }

  @ParameterizedTest
  @CsvSource({"1,1", "3,3", "5,5", "0,1", "-7,1", "99,5"})
  @DisplayName("a minimum width below the floor is raised, and one above the maximum comes down")
  void minimumWidthIsClamped(final int configured, final int expected) {
    assertEquals(expected, bounds(2, 5, configured, 5).minDoorWidth());
  }

  @ParameterizedTest
  @CsvSource({"5,2", "4,3", "3,2", "5,3"})
  @DisplayName("a minimum height above the maximum comes down to it rather than blocking startup")
  void aMinimumHeightAboveTheMaximumComesDownToIt(final int minHeight, final int maxHeight) {
    final MultiBlockConfig config = bounds(minHeight, maxHeight, 1, 5);

    assertEquals(maxHeight, config.minDoorHeight());
    assertEquals(maxHeight, config.maxDoorHeight());
  }

  @ParameterizedTest
  @CsvSource({"5,1", "4,2", "3,1", "5,4"})
  @DisplayName("a minimum width above the maximum comes down to it rather than blocking startup")
  void aMinimumWidthAboveTheMaximumComesDownToIt(final int minWidth, final int maxWidth) {
    final MultiBlockConfig config = bounds(2, 5, minWidth, maxWidth);

    assertEquals(maxWidth, config.minDoorWidth());
    assertEquals(maxWidth, config.maxDoorWidth());
  }

  @Test
  @DisplayName("an impossible pair still leaves a placeable size rather than no size at all")
  void anImpossiblePairStillLeavesAPlaceableSize() {
    final MultiBlockConfig config = bounds(99, -99, 99, -99);

    assertTrue(config.minDoorHeight() <= config.maxDoorHeight());
    assertTrue(config.minDoorWidth() <= config.maxDoorWidth());
    assertEquals(DoorBounds.LOWEST_HEIGHT, config.maxDoorHeight());
    assertEquals(DoorBounds.NARROWEST_WIDTH, config.maxDoorWidth());
  }

  @Test
  @DisplayName("lowering the maximum drags an equal minimum down with it")
  void loweringTheMaximumDragsTheMinimumDown() {
    final MultiBlockConfig config = bounds(5, 3, 5, 2);

    assertEquals(3, config.minDoorHeight());
    assertEquals(2, config.minDoorWidth());
  }

  @ParameterizedTest
  @CsvSource({
    "2,2",
    "3,3",
    "4,4",
    "5,5",
    "1,2",
    "0,2",
    "-7,2",
    "6,6",
    "99,99",
    "2147483647,2147483647"
  })
  @DisplayName(
      "a maximum height below the floor is raised, and anything above it is taken as given")
  void heightIsHeldAboveItsFloor(final int configured, final int expected) {
    assertEquals(
        expected,
        new MultiBlockConfig(
                MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
                configured,
                MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
                5,
                true)
            .maxDoorHeight());
  }

  @ParameterizedTest
  @CsvSource({"1,1", "2,2", "5,5", "0,1", "-7,1", "6,6", "99,99", "-2147483648,1"})
  @DisplayName("a maximum width below the floor is raised, and anything above it is taken as given")
  void widthIsHeldAboveItsFloor(final int configured, final int expected) {
    assertEquals(
        expected,
        new MultiBlockConfig(
                MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
                5,
                MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
                configured,
                true)
            .maxDoorWidth());
  }

  @Test
  @DisplayName("clamping one dimension leaves the other alone")
  void clampingIsIndependentPerDimension() {
    final MultiBlockConfig config =
        new MultiBlockConfig(
            MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
            99,
            MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
            1,
            false);

    assertEquals(99, config.maxDoorHeight());
    assertEquals(1, config.maxDoorWidth());
  }

  @Test
  @DisplayName("the floors are physical minimums, and nothing above them is capped")
  void onlyTheFloorsAreFixed() {
    final MultiBlockConfig wide = new MultiBlockConfig(2, 40, 1, 64, true);

    assertEquals(40, wide.maxDoorHeight(), "a configured height is not capped");
    assertEquals(64, wide.maxDoorWidth(), "a configured width is not capped");
  }

  @Test
  @DisplayName("the bounds read back as the bounds that were configured")
  void boundsRoundTrip() {
    assertEquals(new DoorBounds(3, 4, 2, 4), bounds(3, 4, 2, 4).bounds());
  }

  @Test
  @DisplayName("replacing the bounds keeps the splitting choice")
  void replacingTheBoundsKeepsSplitting() {
    final MultiBlockConfig config =
        new MultiBlockConfig(2, 5, 1, 5, false).withBounds(new DoorBounds(3, 4, 2, 4));

    assertEquals(new DoorBounds(3, 4, 2, 4), config.bounds());
    assertFalse(config.splitWideDoorsIntoDoubleDoors());
  }

  @Test
  @DisplayName("replacing the splitting choice keeps the bounds")
  void replacingSplittingKeepsTheBounds() {
    final MultiBlockConfig config = bounds(3, 4, 2, 4).withSplitWideDoorsIntoDoubleDoors(false);

    assertEquals(new DoorBounds(3, 4, 2, 4), config.bounds());
    assertFalse(config.splitWideDoorsIntoDoubleDoors());
  }

  @Test
  @DisplayName("bounds handed in incoherent are still clamped on the way through")
  void replacingTheBoundsStillClamps() {
    final MultiBlockConfig config = bounds(2, 5, 1, 5).withBounds(new DoorBounds(9, 3, 9, 2));

    assertEquals(new DoorBounds(3, 3, 2, 2), config.bounds());
  }
}
