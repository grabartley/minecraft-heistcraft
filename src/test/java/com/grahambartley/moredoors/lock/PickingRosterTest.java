package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickingRosterTest {

  private static final UUID BURGLAR = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final UUID ACCOMPLICE = UUID.fromString("66666666-7777-8888-9999-aaaaaaaaaaaa");

  @Test
  @DisplayName("the first picker is news even though the roster started empty")
  void reportsTheFirstPicker() {
    assertEquals(Optional.of(Set.of(BURGLAR)), new PickingRoster().changedTo(Set.of(BURGLAR)));
  }

  @Test
  @DisplayName("the same pickers twice running are not sent twice")
  void staysQuietWhileNothingChanges() {
    final PickingRoster roster = new PickingRoster();
    roster.changedTo(Set.of(BURGLAR));

    assertTrue(roster.changedTo(Set.of(BURGLAR)).isEmpty());
  }

  @Test
  @DisplayName("a picker joining or leaving is news")
  void reportsEveryChange() {
    final PickingRoster roster = new PickingRoster();
    roster.changedTo(Set.of(BURGLAR));

    assertEquals(
        Optional.of(Set.of(BURGLAR, ACCOMPLICE)), roster.changedTo(Set.of(BURGLAR, ACCOMPLICE)));
    assertEquals(Optional.of(Set.of(ACCOMPLICE)), roster.changedTo(Set.of(ACCOMPLICE)));
    assertEquals(Optional.of(Set.of()), roster.changedTo(Set.of()));
  }

  @Test
  @DisplayName("no pickers at all reads as nothing to send when nothing was sent")
  void staysQuietWhenNobodyIsPicking() {
    assertTrue(new PickingRoster().changedTo(Set.of()).isEmpty());
  }

  @Test
  @DisplayName("a missing set of pickers counts as nobody picking")
  void treatsNothingAsNobody() {
    final PickingRoster roster = new PickingRoster();
    roster.changedTo(Set.of(BURGLAR));

    assertEquals(Optional.of(Set.of()), roster.changedTo(null));
  }

  @Test
  @DisplayName("a forgotten roster sends the next set again, so a restarted server is not trusted")
  void forgetsWhatItSent() {
    final PickingRoster roster = new PickingRoster();
    roster.changedTo(Set.of(BURGLAR));
    roster.forget();

    assertEquals(Set.of(), roster.sent());
    assertEquals(Optional.of(Set.of(BURGLAR)), roster.changedTo(Set.of(BURGLAR)));
  }
}
