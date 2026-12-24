package com.grahambartley.heistcraft.hearing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
}
