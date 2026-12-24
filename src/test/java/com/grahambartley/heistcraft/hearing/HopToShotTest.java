package com.grahambartley.heistcraft.hearing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HopToShotTest {

  @Test
  @DisplayName("a slime has five seconds to get a block nearer")
  void isCheckedEveryFiveSeconds() {
    assertEquals(5 * 20, HopToShot.CHECKED_EVERY_TICKS);
  }

  @ParameterizedTest
  @CsvSource({"0,5,0", "-5,0,90", "0,-5,-180", "5,0,-90", "-5,5,45"})
  @DisplayName("a slime heads for the shot in the game's own compass")
  void headsForTheShot(final double east, final double south, final float yaw) {
    assertEquals(yaw, HopToShot.yawAlong(east, south), 0.001f);
  }
}
