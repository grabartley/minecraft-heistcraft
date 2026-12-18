package com.grahambartley.heistcraft.vault.disguise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.disguise.SuspicionRules.Watch;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SuspicionRulesTest {

  private static Watch seen(
      final boolean close,
      final boolean sprinting,
      final boolean armed,
      final boolean carryingLoot,
      final boolean staffOnly) {
    return new Watch(true, close, sprinting, armed, carryingLoot, staffOnly);
  }

  @ParameterizedTest
  @CsvSource({
    "false,false,false,false,false,0",
    "true,false,false,false,false,5",
    "false,true,false,false,false,10",
    "false,false,true,false,false,15",
    "false,false,false,true,false,10",
    "false,false,false,false,true,8",
    "true,true,true,true,true,48"
  })
  @DisplayName("each thing a guard sees adds its own rate, and they stack")
  void ratesStack(
      final boolean close,
      final boolean sprinting,
      final boolean armed,
      final boolean carryingLoot,
      final boolean staffOnly,
      final int rise) {
    assertEquals(
        rise, SuspicionRules.risePerSecond(seen(close, sprinting, armed, carryingLoot, staffOnly)));
  }

  @Test
  @DisplayName("standing in plain sight at a distance raises nothing")
  void calmSightRaisesNothing() {
    assertEquals(120, SuspicionRules.nextTenths(120, seen(false, false, false, false, false), 100));
  }

  @Test
  @DisplayName("one second close to a guard adds five suspicion")
  void closeAddsFive() {
    assertEquals(50, SuspicionRules.nextTenths(0, seen(true, false, false, false, false), 100));
  }

  @ParameterizedTest
  @CsvSource({"10,5", "50,25", "100,50", "250,125", "500,250"})
  @DisplayName("the gain setting scales each rise")
  void gainScales(final int gain, final int tenths) {
    assertEquals(
        tenths, SuspicionRules.nextTenths(0, seen(true, false, false, false, false), gain));
  }

  @Test
  @DisplayName("suspicion never climbs past full")
  void capsAtFull() {
    assertEquals(
        SuspicionRules.FULL_TENTHS,
        SuspicionRules.nextTenths(990, seen(true, true, true, true, true), 500));
  }

  @Test
  @DisplayName("out of sight, suspicion falls five a second")
  void unseenFalls() {
    assertEquals(450, SuspicionRules.nextTenths(500, Watch.UNSEEN, 100));
    assertEquals(0, SuspicionRules.nextTenths(30, Watch.UNSEEN, 100));
  }

  @Test
  @DisplayName("falling never goes below zero")
  void fallStopsAtZero() {
    assertEquals(0, SuspicionRules.fallen(0));
    assertEquals(0, SuspicionRules.fallen(49));
    assertEquals(1, SuspicionRules.fallen(51));
  }

  @ParameterizedTest
  @CsvSource({"0,0", "9,0", "10,1", "735,73", "1000,100"})
  @DisplayName("the shown value is whole suspicion points")
  void shownRoundsDown(final int tenths, final int shown) {
    assertEquals(shown, SuspicionRules.shown(tenths));
  }

  @Test
  @DisplayName("cover blows only at full suspicion")
  void blowsAtFull() {
    assertFalse(SuspicionRules.blown(999));
    assertTrue(SuspicionRules.blown(1000));
  }

  @Test
  @DisplayName("a sprinting, armed player at full gain is blown in under five seconds")
  void recklessPlayerIsBlownFast() {
    final Watch reckless = seen(true, true, true, false, false);
    int tenths = 0;
    int seconds = 0;
    while (!SuspicionRules.blown(tenths)) {
      tenths = SuspicionRules.nextTenths(tenths, reckless, 100);
      seconds++;
    }
    assertEquals(4, seconds);
  }
}
