package com.grahambartley.moredoors.client.render.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StrideClockTest {

  @ParameterizedTest
  @CsvSource({"0.0, 0", "2.0, 500", "4.0, 0", "6.0, 500", "-2.0, 500"})
  void theClipFollowsTheFeet(final float limbAngle, final long expected) {
    assertEquals(expected, StrideClock.millis(limbAngle, 4.0f, 1.0f));
  }
}
