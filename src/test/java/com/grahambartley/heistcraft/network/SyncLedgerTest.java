package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.crew.CrewMate;
import com.grahambartley.heistcraft.crew.CrewState;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SyncLedgerTest {

  private static final UUID VIEWER = UUID.randomUUID();
  private static final UUID OTHER = UUID.randomUUID();
  private static final UUID MATE = UUID.randomUUID();
  private static final CrewSyncPayload FINE =
      new CrewSyncPayload(List.of(new CrewMate(MATE, "Mate", CrewState.FINE)));
  private static final CrewSyncPayload OUT =
      new CrewSyncPayload(List.of(new CrewMate(MATE, "Mate", CrewState.OUT)));

  private final SyncLedger<CrewSyncPayload> ledger = new SyncLedger<>();

  @Test
  @DisplayName("a viewer who was sent nothing needs even the empty list")
  void firstSendIsNews() {
    assertTrue(ledger.isNews(VIEWER, CrewSyncPayload.NO_CREW));
    assertTrue(ledger.isNews(VIEWER, FINE));
  }

  @Test
  @DisplayName("the same list is not sent twice")
  void sameListIsNotNews() {
    ledger.sent(VIEWER, FINE);

    assertFalse(ledger.isNews(VIEWER, new CrewSyncPayload(List.copyOf(FINE.mates()))));
  }

  @Test
  @DisplayName("a mate's state changing is news")
  void stateChangeIsNews() {
    ledger.sent(VIEWER, FINE);

    assertTrue(ledger.isNews(VIEWER, OUT));
  }

  @Test
  @DisplayName("leaving the crew is news")
  void leavingIsNews() {
    ledger.sent(VIEWER, FINE);

    assertTrue(ledger.isNews(VIEWER, CrewSyncPayload.NO_CREW));
  }

  @Test
  @DisplayName("each viewer is tracked on their own")
  void perViewer() {
    ledger.sent(VIEWER, FINE);

    assertTrue(ledger.isNews(OTHER, FINE));
  }

  @Test
  @DisplayName("a viewer who rejoins is sent their list again")
  void forget() {
    ledger.sent(VIEWER, FINE);
    ledger.forget(VIEWER);

    assertTrue(ledger.isNews(VIEWER, FINE));
  }

  @Test
  @DisplayName("a new server starts with nothing sent")
  void clear() {
    ledger.sent(VIEWER, FINE);
    ledger.sent(OTHER, OUT);
    ledger.clear();

    assertTrue(ledger.isNews(VIEWER, FINE));
    assertTrue(ledger.isNews(OTHER, OUT));
  }
}
