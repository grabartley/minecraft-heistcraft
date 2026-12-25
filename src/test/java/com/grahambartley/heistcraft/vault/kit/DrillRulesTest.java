package com.grahambartley.heistcraft.vault.kit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.lock.LockMetal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class DrillRulesTest {

  @ParameterizedTest
  @EnumSource(value = LockMetal.class, names = "NETHERITE", mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("every metal below netherite takes a drill")
  void mountsBelowNetherite(final LockMetal metal) {
    assertEquals(DrillRules.Verdict.MOUNT, DrillRules.verdict(true, metal));
  }

  @Test
  @DisplayName("netherite refuses a drill")
  void refusesNetherite() {
    assertEquals(DrillRules.Verdict.NETHERITE, DrillRules.verdict(true, LockMetal.NETHERITE));
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("drillEnabled off refuses every metal")
  void turnedOff(final LockMetal metal) {
    assertEquals(DrillRules.Verdict.TURNED_OFF, DrillRules.verdict(false, metal));
  }

  @Test
  @DisplayName("a guard counts out to eight blocks")
  void guardRadius() {
    assertTrue(DrillRules.guards(64.0, DrillRules.GUARD_RADIUS));
    assertFalse(DrillRules.guards(64.1, DrillRules.GUARD_RADIUS));
  }

  @Test
  @DisplayName("a Muscle counts out to twelve blocks")
  void muscleGuardRadius() {
    assertTrue(DrillRules.guards(144.0, DrillRules.MUSCLE_GUARD_RADIUS));
    assertFalse(DrillRules.guards(144.1, DrillRules.MUSCLE_GUARD_RADIUS));
  }

  @ParameterizedTest
  @CsvSource({"180, 1, 180", "180, 0.9, 162", "180, 0.8, 144", "180, 0.7, 126", "31, 0.9, 28"})
  @DisplayName("the drill is through once it has run for its share of drillSeconds")
  void through(final int drillSeconds, final double timeShare, final int needed) {
    assertFalse(DrillRules.isThrough(needed - 1, drillSeconds, timeShare));
    assertTrue(DrillRules.isThrough(needed, drillSeconds, timeShare));
  }
}
