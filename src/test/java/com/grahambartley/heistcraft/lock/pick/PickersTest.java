package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickersTest {

  private static final UUID TIMED = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final UUID PUZZLING = UUID.fromString("66666666-7777-8888-9999-aaaaaaaaaaaa");

  @Test
  @DisplayName("a player is picking whether they are on the timer or in the minigame")
  void mergesBothKindsOfAttempt() {
    assertEquals(Set.of(TIMED, PUZZLING), Pickers.merged(Set.of(TIMED), Set.of(PUZZLING)));
  }

  @Test
  @DisplayName("a player counted twice is still one picker")
  void countsAPlayerOnce() {
    assertEquals(Set.of(TIMED), Pickers.merged(Set.of(TIMED), Set.of(TIMED)));
  }

  @Test
  @DisplayName("nobody picking merges to nobody rather than throwing")
  void mergesNothing() {
    assertTrue(Pickers.merged(null, null).isEmpty());
    assertTrue(Pickers.merged(Set.of(), Set.of()).isEmpty());
  }

  @Test
  @DisplayName("the merged set cannot be edited by whoever receives it")
  void handsBackAnUnmodifiableSet() {
    assertThrowsUnsupported(Pickers.merged(Set.of(TIMED), Set.of()));
  }

  private void assertThrowsUnsupported(final Set<UUID> pickers) {
    org.junit.jupiter.api.Assertions.assertThrows(
        UnsupportedOperationException.class, () -> pickers.add(PUZZLING));
  }
}
