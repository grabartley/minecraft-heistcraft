package com.grahambartley.heistcraft.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MarkDwellTest {

  private static final UUID GUARD = UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final UUID OTHER = UUID.fromString("00000000-0000-0000-0000-000000000002");

  @Test
  @DisplayName("a guard is marked after one second through the spyglass, once")
  void marksAfterOneSecond() {
    final MarkDwell dwell = new MarkDwell();
    for (int tick = 1; tick < MarkDwell.MARK_TICKS; tick++) {
      assertEquals(Optional.empty(), dwell.advance(Optional.of(GUARD)));
    }
    assertEquals(Optional.of(GUARD), dwell.advance(Optional.of(GUARD)));
    assertEquals(Optional.empty(), dwell.advance(Optional.of(GUARD)));
  }

  @Test
  @DisplayName("losing sight or switching guards starts again")
  void switchingStartsAgain() {
    final MarkDwell dwell = new MarkDwell();
    for (int tick = 1; tick < MarkDwell.MARK_TICKS; tick++) {
      dwell.advance(Optional.of(GUARD));
    }
    for (int tick = 1; tick < MarkDwell.MARK_TICKS; tick++) {
      assertEquals(Optional.empty(), dwell.advance(Optional.of(OTHER)));
    }
    dwell.advance(Optional.empty());
    for (int tick = 1; tick < MarkDwell.MARK_TICKS; tick++) {
      assertEquals(Optional.empty(), dwell.advance(Optional.of(OTHER)));
    }
    assertEquals(Optional.of(OTHER), dwell.advance(Optional.of(OTHER)));
  }
}
