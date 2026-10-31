package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.lock.PickControl;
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
    assertEquals(40, new PickInput().aim(40).angle());
  }

  @Test
  @DisplayName("stepping moves the pick from where it is")
  void steppingMovesFromThePick() {
    final PickInput input = new PickInput();
    input.aim(40);

    assertEquals(42, input.stepAngle(2).angle());
  }

  @Test
  @DisplayName("the pick cannot be aimed or stepped while turning")
  void turningHoldsThePick() {
    final PickInput input = new PickInput();
    input.aim(40);
    input.press();

    assertEquals(40, input.aim(120).angle());
    assertEquals(40, input.stepAngle(2).angle());
    assertTrue(input.control().turning());
  }

  @Test
  @DisplayName("letting go stops the turn and frees the pick")
  void releasingFreesThePick() {
    final PickInput input = new PickInput();
    input.aim(40);
    input.press();

    assertFalse(input.release().turning());
    assertEquals(120, input.aim(120).angle());
  }
}
