package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.lock.pick.PickFinish;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickReadoutTest {

  @ParameterizedTest
  @CsvSource({
    "NONE,false,more-doors.screen.lockpicking.aim",
    "NONE,true,more-doors.screen.lockpicking.stuck",
    "UNLOCKED,false,more-doors.screen.lockpicking.unlocked",
    "SNAPPED,true,more-doors.screen.lockpicking.snapped",
    "RELOADING,false,more-doors.screen.lockpicking.reloading"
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
        LockpickingSheet.FAILED, PickReadout.finishBadge(PickFinish.SNAPPED).orElseThrow());
    assertTrue(PickReadout.finishBadge(PickFinish.NONE).isEmpty());
  }
}
