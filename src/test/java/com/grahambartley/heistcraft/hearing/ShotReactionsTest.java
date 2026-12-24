package com.grahambartley.heistcraft.hearing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShotReactionsTest {

  private static final int TICKS_PER_SECOND = 20;

  @Test
  @DisplayName("a clerk hides, and a bailiff or golem faces the shot, for 10 seconds")
  void answersForTenSeconds() {
    assertEquals(10 * TICKS_PER_SECOND, ShotReactions.ANSWER_TICKS);
  }

  @Test
  @DisplayName("an animal is in danger for 2 seconds after a shot")
  void boltsForTwoSeconds() {
    assertEquals(2 * TICKS_PER_SECOND, ShotReactions.BOLT_TICKS);
  }

  @ParameterizedTest
  @CsvSource({"0,5,0", "-5,0,90", "0,-5,-180", "5,0,-90", "-5,5,45"})
  @DisplayName("a slime heads for the shot in the game's own compass")
  void headsForTheShot(final double east, final double south, final float yaw) {
    assertEquals(yaw, ShotReactions.yawAlong(east, south), 0.001f);
  }
}
