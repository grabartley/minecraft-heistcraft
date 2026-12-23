package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickPauseTest {

  @Test
  @DisplayName("a pause keeps its reason until its last tick runs out")
  void runsOut() {
    final PickPause pause = new PickPause(PickFinish.RELOADING, 2);

    assertTrue(pause.ticked().isRunning());
    assertEquals(PickFinish.RELOADING, pause.ticked().reason());
    assertFalse(pause.ticked().ticked().isRunning());
    assertEquals(PickPause.NONE, pause.ticked().ticked());
    assertEquals(PickPause.NONE, PickPause.NONE.ticked());
  }
}
