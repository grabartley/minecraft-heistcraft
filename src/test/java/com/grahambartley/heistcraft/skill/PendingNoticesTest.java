package com.grahambartley.heistcraft.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PendingNoticesTest {

  @Test
  @DisplayName("experience paid by two deaths before a respawn is told as one number")
  void experienceAddsUp() {
    assertEquals(125, PendingNotices.NONE.withExperience(50).withExperience(75).experience());
  }

  @Test
  @DisplayName("a notice is ready once its delay has run out, and not before")
  void waitsOutItsDelay() {
    PendingNotices pending = PendingNotices.NONE.withPoint().held(2);
    assertFalse(pending.ready());
    pending = pending.waited();
    assertFalse(pending.ready());
    pending = pending.waited();
    assertTrue(pending.ready());
    assertEquals(0, pending.waited().delay());
  }

  @Test
  @DisplayName("a shorter hold never cuts a longer one")
  void keepsTheLongerHold() {
    assertEquals(60, PendingNotices.NONE.withPoint().held(60).held(20).delay());
  }

  @Test
  @DisplayName("the point is told three seconds after the experience")
  void pointFollowsExperience() {
    assertEquals(
        new PendingNotices(0, true, 60),
        PendingNotices.NONE.withPoint().withExperience(50).experienceShown());
  }

  @Test
  @DisplayName("nothing is pending without experience or a point, even while held")
  void emptyWithoutNews() {
    assertTrue(PendingNotices.NONE.held(60).isEmpty());
    assertFalse(PendingNotices.NONE.withPoint().isEmpty());
    assertFalse(PendingNotices.NONE.withExperience(1).isEmpty());
  }

  @Test
  @DisplayName("notices are saved and read back whole")
  void savesAndReads() {
    final PendingNotices pending = new PendingNotices(50, true, 20);
    assertEquals(
        pending,
        PendingNotices.CODEC
            .parse(
                JsonOps.INSTANCE,
                PendingNotices.CODEC.encodeStart(JsonOps.INSTANCE, pending).getOrThrow())
            .getOrThrow());
  }
}
