package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.lock.PickControl;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickInputTest {

  @Test
  @DisplayName("the pick starts resting under the first pin")
  void startsResting() {
    assertEquals(PickControl.RESTING, new PickInput(4).control());
  }

  @Test
  @DisplayName("pointing at a pin moves the pick under it, but never past the last pin")
  void hoveringChoosesAPin() {
    final PickInput input = new PickInput(4);

    assertEquals(2, input.hover(2).pin());
    assertEquals(3, input.hover(9).pin());
  }

  @Test
  @DisplayName("dragging up lifts the pin, and the pick stays on it wherever the mouse drifts")
  void draggingLiftsTheChosenPin() {
    final PickInput input = new PickInput(4);
    input.hover(1);
    input.press(100.0);

    assertEquals(new PickControl(1, 0, 5), input.drag(100.0 - 5 * PickInput.DRAG_PER_LIFT));
    assertEquals(1, input.hover(3).pin());
    assertTrue(input.isDragging());
  }

  @Test
  @DisplayName("dragging down below where it started never lowers the pin into the plug")
  void draggingDownStopsAtRest() {
    final PickInput input = new PickInput(4);
    input.press(100.0);

    assertEquals(0, input.drag(140.0).lift());
  }

  @Test
  @DisplayName("letting go of the mouse drops the pick back to rest")
  void releasingDropsTheLift() {
    final PickInput input = new PickInput(4);
    input.press(100.0);
    input.drag(60.0);

    assertEquals(0, input.release().lift());
    assertFalse(input.isDragging());
  }

  @Test
  @DisplayName("moving the mouse without pressing lifts nothing")
  void draggingWithoutPressingDoesNothing() {
    assertEquals(0, new PickInput(4).drag(0.0).lift());
  }

  @Test
  @DisplayName("tension is kept between slack and the most the wrench gives, and survives a lift")
  void tensionIsClamped() {
    final PickInput input = new PickInput(4);

    assertEquals(0, input.stepTension(-1).tension());
    for (int step = 0; step < 9; step++) {
      input.stepTension(1);
    }
    assertEquals(PuzzleDifficulty.MOST_TENSION, input.control().tension());
    input.press(100.0);
    assertEquals(PuzzleDifficulty.MOST_TENSION, input.drag(80.0).tension());
  }

  @Test
  @DisplayName("stepping to another pin drops the lift on the last one")
  void steppingPinsDropsTheLift() {
    final PickInput input = new PickInput(4);
    input.stepLift(6);

    final PickControl moved = input.stepPin(1);

    assertEquals(1, moved.pin());
    assertEquals(0, moved.lift());
    assertEquals(0, input.stepPin(-5).pin());
  }

  @Test
  @DisplayName("a pin being lifted by the keys is not let go by the mouse wandering")
  void aKeyLiftHoldsThePin() {
    final PickInput input = new PickInput(4);
    input.stepLift(3);

    assertEquals(new PickControl(0, 0, 3), input.hover(2));
  }

  @Test
  @DisplayName("a pin chosen with the keys stays chosen until the mouse points at another pin")
  void aKeyStepSurvivesAStillMouse() {
    final PickInput input = new PickInput(4);
    input.hover(1);
    input.stepPin(2);

    assertEquals(3, input.hover(1).pin());
    assertEquals(2, input.hover(2).pin());
  }
}
