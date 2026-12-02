package com.grahambartley.heistcraft.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickCuesTest {

  @Test
  @DisplayName("moving the pick ticks quietly, at one pitch, so it gives nothing away")
  void aSweepTicks() {
    final float first = PickCues.sweep(10, 20, PickCues.SWEEP_EVERY).orElseThrow().pitch();
    final float second = PickCues.sweep(100, 90, PickCues.SWEEP_EVERY).orElseThrow().pitch();

    assertEquals(first, second);
  }

  @Test
  @DisplayName("a still pick makes no sound and a moving one only sounds on its beat")
  void aSweepKeepsItsBeat() {
    assertTrue(PickCues.sweep(10, 10, PickCues.SWEEP_EVERY).isEmpty());
    assertTrue(PickCues.sweep(10, 20, PickCues.SWEEP_EVERY + 1).isEmpty());
  }

  @Test
  @DisplayName("the lock's scrape rises the further it turns")
  void theTurnRises() {
    assertTrue(
        PickCues.turn(60, 66).orElseThrow().pitch() > PickCues.turn(0, 6).orElseThrow().pitch());
  }

  @Test
  @DisplayName("a lock that is not turning further is silent")
  void aStillLockIsSilent() {
    assertTrue(PickCues.turn(30, 30).isEmpty());
    assertTrue(PickCues.turn(30, 18).isEmpty());
  }

  @Test
  @DisplayName("rising strain creaks higher, on its beat")
  void risingStrainCreaks() {
    assertTrue(
        PickCues.creak(0.8f, 0.9f, PickCues.CREAK_EVERY).orElseThrow().pitch()
            > PickCues.creak(0.1f, 0.2f, PickCues.CREAK_EVERY).orElseThrow().pitch());
    assertTrue(PickCues.creak(0.1f, 0.2f, PickCues.CREAK_EVERY + 1).isEmpty());
  }

  @Test
  @DisplayName("falling strain is silent")
  void fallingStrainIsSilent() {
    assertTrue(PickCues.creak(0.5f, 0.4f, PickCues.CREAK_EVERY).isEmpty());
  }
}
