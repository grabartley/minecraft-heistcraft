package com.grahambartley.heistcraft.vault.pocket;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.pocket.PocketRules.Approach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PocketRulesTest {

  @Test
  @DisplayName("a lift takes 40 ticks and an impression 60, from within 1.5 blocks")
  void numbers() {
    assertEquals(40, PocketRules.TICKS);
    assertEquals(60, PocketRules.IMPRESSION_TICKS);
    assertEquals(1.5, PocketRules.REACH);
  }

  @ParameterizedTest
  @CsvSource({
    "true,1.5,180,true",
    "true,1.51,180,false",
    "false,1.0,180,false",
    "true,0.0,81,true",
    "true,0.0,-81,true",
    "true,0.0,80,false",
    "true,0.0,-80,false",
    "true,0.0,0,false"
  })
  @DisplayName("a standing guard is robbed by a sneaking thief from behind or beside")
  void standing(
      final boolean sneaking, final double gap, final double yawOff, final boolean allowed) {
    assertEquals(allowed, PocketRules.mayStart(new Approach(false, sneaking, gap, yawOff)));
  }

  @ParameterizedTest
  @CsvSource({"false,1.5,0,true", "false,1.51,0,false", "true,1.0,0,false"})
  @DisplayName("a guard on the floor is robbed from any side without sneaking")
  void lying(final boolean sneaking, final double gap, final double yawOff, final boolean allowed) {
    assertEquals(allowed, PocketRules.mayStart(new Approach(true, sneaking, gap, yawOff)));
  }

  @ParameterizedTest
  @CsvSource({
    "false,true,1.5,0,true",
    "false,true,1.51,180,false",
    "false,false,1.0,180,false",
    "true,false,1.5,0,true",
    "true,true,1.5,0,true",
    "true,false,1.51,0,false"
  })
  @DisplayName("a lift goes on when he turns, and ends when the thief stands up or moves away")
  void goingOn(
      final boolean lying,
      final boolean sneaking,
      final double gap,
      final double yawOff,
      final boolean allowed) {
    assertEquals(allowed, PocketRules.mayGoOn(new Approach(lying, sneaking, gap, yawOff)));
  }
}
