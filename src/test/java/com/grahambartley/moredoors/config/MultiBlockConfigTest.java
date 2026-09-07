package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
  @DisplayName("a minimum height outside the supported range is clamped rather than rejected")
  void minimumHeightIsClamped(final int configured, final int expected) {
    assertEquals(expected, bounds(configured, 5, 1, 5).minDoorHeight());
  }

  @ParameterizedTest
  @CsvSource({"1,1", "3,3", "5,5", "0,1", "-7,1", "99,5"})
  @DisplayName("a minimum width outside the supported range is clamped rather than rejected")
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
    assertEquals(MultiBlockConfig.LOWEST_DOOR_HEIGHT, config.maxDoorHeight());
    assertEquals(MultiBlockConfig.NARROWEST_DOOR_WIDTH, config.maxDoorWidth());
  }

  @Test
  @DisplayName("lowering the maximum drags an equal minimum down with it")
  void loweringTheMaximumDragsTheMinimumDown() {
    final MultiBlockConfig config = bounds(5, 3, 5, 2);

    assertEquals(3, config.minDoorHeight());
    assertEquals(2, config.minDoorWidth());
  }

  @ParameterizedTest
  @CsvSource({"2,2", "3,3", "4,4", "5,5", "1,2", "0,2", "-7,2", "6,5", "99,5", "2147483647,5"})
  @DisplayName("a height outside the supported range is clamped rather than rejected")
  void heightIsClamped(final int configured, final int expected) {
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
  @CsvSource({"1,1", "2,2", "5,5", "0,1", "-7,1", "6,5", "99,5", "-2147483648,1"})
  @DisplayName("a width outside the supported range is clamped rather than rejected")
  void widthIsClamped(final int configured, final int expected) {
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

    assertEquals(5, config.maxDoorHeight());
    assertEquals(1, config.maxDoorWidth());
  }

  @Test
  @DisplayName("the supported bounds match the sizes the mod advertises")
  void boundsMatchTheAdvertisedRange() {
    assertEquals(2, MultiBlockConfig.LOWEST_DOOR_HEIGHT);
    assertEquals(5, MultiBlockConfig.HIGHEST_DOOR_HEIGHT);
    assertEquals(1, MultiBlockConfig.NARROWEST_DOOR_WIDTH);
    assertEquals(5, MultiBlockConfig.WIDEST_DOOR_WIDTH);
  }
}
