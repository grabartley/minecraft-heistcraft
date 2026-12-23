package com.grahambartley.heistcraft.client.downed;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.network.ReviveHoldPayload;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HoldReportsTest {

  private static final int MATE = 7;

  private final HoldReports reports = new HoldReports();

  @Test
  @DisplayName("holding nobody says nothing, and a hold is told once at the start and the end")
  void changes() {
    assertFalse(reports.due(ReviveHoldPayload.NOBODY));
    assertTrue(reports.due(MATE));
    assertFalse(reports.due(MATE));
    assertTrue(reports.due(MATE + 1));
    assertTrue(reports.due(ReviveHoldPayload.NOBODY));
    for (int tick = 0; tick < 3 * HoldReports.REPEAT_TICKS; tick++) {
      assertFalse(reports.due(ReviveHoldPayload.NOBODY));
    }
  }

  @Test
  @DisplayName(
      "a long hold is told again every half second, in case the server refused it at first")
  void repeats() {
    assertTrue(reports.due(MATE));
    for (int tick = 1; tick < HoldReports.REPEAT_TICKS; tick++) {
      assertFalse(reports.due(MATE));
    }
    assertTrue(reports.due(MATE));
  }

  @Test
  @DisplayName("a hold from the last world is forgotten")
  void reset() {
    reports.due(MATE);
    reports.reset();
    assertFalse(reports.due(ReviveHoldPayload.NOBODY));
    assertTrue(reports.due(MATE));
  }
}
