package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClerkNervesTest {

  private static final UUID SEEN = new UUID(0L, 1L);
  private static final UUID UNSEEN = new UUID(0L, 2L);

  private final ClerkNerves nerves = new ClerkNerves();

  @Test
  @DisplayName("a clerk fears only the players he has seen")
  void onlyThoseSeen() {
    nerves.saw(SEEN, 10L);
    assertTrue(nerves.fears(SEEN, 10L));
    assertFalse(nerves.fears(UNSEEN, 10L));
  }

  @Test
  @DisplayName("the fright lasts 100 ticks from the last time he saw them")
  void wearsOff() {
    nerves.saw(SEEN, 0L);
    assertTrue(nerves.fears(SEEN, 99L));
    assertFalse(nerves.fears(SEEN, 100L));
    nerves.saw(SEEN, 50L);
    assertTrue(nerves.fears(SEEN, 149L));
    assertFalse(nerves.fears(SEEN, 150L));
  }
}
