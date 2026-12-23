package com.grahambartley.heistcraft.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.lock.pick.PickFinish;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickReadoutTest {

  @ParameterizedTest
  @CsvSource({
    "NONE,false,heistcraft.screen.lockpicking.aim",
    "NONE,true,heistcraft.screen.lockpicking.stuck",
    "UNLOCKED,false,heistcraft.screen.lockpicking.unlocked",
    "SNAPPED,true,heistcraft.screen.lockpicking.snapped",
    "RELOADING,false,heistcraft.screen.lockpicking.reloading",
    "HALF_DONE,false,heistcraft.screen.lockpicking.half_done"
  })
  @DisplayName("the label says what the player should do or how it ended")
  void labelsTheMoment(final PickFinish finish, final boolean stuck, final String key) {
    assertEquals(key, PickReadout.labelKey(finish, stuck));
  }

  @Test
  @DisplayName("only a finished attempt shows a badge")
  void badgesTheFinish() {
    assertEquals(
        LockpickingSheet.OPENED, PickReadout.finishBadge(PickFinish.UNLOCKED).orElseThrow());
    assertEquals(
        LockpickingSheet.OPENED, PickReadout.finishBadge(PickFinish.HALF_DONE).orElseThrow());
    assertEquals(
        LockpickingSheet.FAILED, PickReadout.finishBadge(PickFinish.SNAPPED).orElseThrow());
    assertTrue(PickReadout.finishBadge(PickFinish.NONE).isEmpty());
  }
}
