package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.JsonOps;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickedPocketTest {

  private static final UUID FIRST = new UUID(0L, 1L);
  private static final UUID SECOND = new UUID(0L, 2L);

  @Test
  @DisplayName("each thief is remembered on their own")
  void remembersEachThief() {
    final PickedPocket once = PickedPocket.UNTOUCHED.withRobber(FIRST, false);
    assertTrue(once.robbedBy(FIRST));
    assertFalse(once.robbedBy(SECOND));
    assertTrue(once.withRobber(SECOND, false).robbedBy(FIRST));
    assertTrue(once.withRobber(SECOND, false).robbedBy(SECOND));
  }

  @Test
  @DisplayName("a taken key stays gone")
  void keyStaysGone() {
    assertFalse(PickedPocket.UNTOUCHED.withRobber(FIRST, false).keyGone());
    assertTrue(PickedPocket.UNTOUCHED.withRobber(FIRST, true).withRobber(SECOND, false).keyGone());
  }

  @Test
  @DisplayName("a picked pocket survives being saved")
  void saves() {
    final PickedPocket pocket = PickedPocket.UNTOUCHED.withRobber(FIRST, true);
    final var saved = PickedPocket.CODEC.encodeStart(JsonOps.INSTANCE, pocket).getOrThrow();
    assertEquals(pocket, PickedPocket.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
  }
}
