package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MultiBlockConfigTest {

  @Test
  @DisplayName("the defaults allow the largest supported door and split wide doors")
  void documentedDefaults() {
    assertEquals(5, MultiBlockConfig.DEFAULT.maxDoorHeight());
    assertEquals(5, MultiBlockConfig.DEFAULT.maxDoorWidth());
    assertTrue(MultiBlockConfig.DEFAULT.splitWideDoorsIntoDoubleDoors());
  }

  @ParameterizedTest
  @CsvSource({"2,2", "3,3", "4,4", "5,5", "1,2", "0,2", "-7,2", "6,5", "99,5", "2147483647,5"})
  @DisplayName("a height outside the supported range is clamped rather than rejected")
  void heightIsClamped(final int configured, final int expected) {
    assertEquals(expected, new MultiBlockConfig(configured, 5, true).maxDoorHeight());
  }

  @ParameterizedTest
  @CsvSource({"1,1", "2,2", "5,5", "0,1", "-7,1", "6,5", "99,5", "-2147483648,1"})
  @DisplayName("a width outside the supported range is clamped rather than rejected")
  void widthIsClamped(final int configured, final int expected) {
    assertEquals(expected, new MultiBlockConfig(5, configured, true).maxDoorWidth());
  }

  @Test
  @DisplayName("clamping one dimension leaves the other alone")
  void clampingIsIndependentPerDimension() {
    final MultiBlockConfig config = new MultiBlockConfig(99, 1, false);

    assertEquals(5, config.maxDoorHeight());
    assertEquals(1, config.maxDoorWidth());
  }

  @Test
  @DisplayName("the supported bounds match the sizes the mod advertises")
  void boundsMatchTheAdvertisedRange() {
    assertEquals(2, MultiBlockConfig.MIN_DOOR_HEIGHT);
    assertEquals(5, MultiBlockConfig.MAX_DOOR_HEIGHT);
    assertEquals(1, MultiBlockConfig.MIN_DOOR_WIDTH);
    assertEquals(5, MultiBlockConfig.MAX_DOOR_WIDTH);
  }
}
