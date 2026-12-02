package com.grahambartley.heistcraft.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.lock.pick.PickControl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickInputTest {

  @Test
  @DisplayName("a new input rests")
  void startsAtRest() {
    assertEquals(PickControl.RESTING, new PickInput().control());
  }

  @Test
  @DisplayName("aiming moves the pick")
  void aimingMovesThePick() {
    assertEquals(40, new PickInput().aim(40, false).angle());
  }

  @Test
  @DisplayName("stepping moves the pick from where it is")
  void steppingMovesFromThePick() {
    final PickInput input = new PickInput();
    input.aim(40, false);

    assertEquals(42, input.stepAngle(2, false).angle());
  }

  @Test
  @DisplayName("the pick cannot be aimed or stepped while turning")
  void turningHoldsThePick() {
    final PickInput input = new PickInput();
    input.aim(40, false);
    input.press();

    assertEquals(40, input.aim(120, false).angle());
    assertEquals(40, input.stepAngle(2, false).angle());
    assertTrue(input.control().turning());
  }

  @Test
  @DisplayName("while the lock springs back the pick stays put")
  void aTurnedLockHoldsThePick() {
    final PickInput input = new PickInput();
    input.aim(40, false);

    assertEquals(40, input.aim(120, true).angle());
  }

  @Test
  @DisplayName("once the lock is at rest the pick catches up with the mouse")
  void thePickCatchesUp() {
    final PickInput input = new PickInput();
    input.aim(40, false);
    input.aim(120, true);

    assertEquals(120, input.follow(false).angle());
  }

  @Test
  @DisplayName("letting go stops the turn")
  void releasingStopsTheTurn() {
    final PickInput input = new PickInput();
    input.aim(40, false);
    input.press();

    assertFalse(input.release().turning());
  }
}
