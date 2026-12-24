package com.grahambartley.heistcraft.vault.kit.hook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.grahambartley.heistcraft.animation.ShippedClips;
import com.grahambartley.shared.animation.api.ClipHand;
import com.grahambartley.shared.animation.api.ClipPlay;
import java.io.IOException;
import net.minecraft.util.Hand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GrapplingHookClipsTest {

  @Test
  @DisplayName("firing kicks once in the hand with the hook")
  void firingPlaysOnce() throws IOException {
    final ClipPlay play = GrapplingHookClips.firing(Hand.MAIN_HAND);
    assertEquals(GrapplingHookClips.FIRE, play.clip());
    assertEquals(ClipHand.MAIN, play.hand());
    assertFalse(play.held());
    for (final JsonObject clip : ShippedClips.bothViewsOf(GrapplingHookClips.FIRE)) {
      assertFalse(clip.has("loop") && clip.get("loop").getAsBoolean());
    }
  }

  @Test
  @DisplayName("riding loops for as long as the pull lasts")
  void ridingIsHeldAndLoops() throws IOException {
    final ClipPlay play = GrapplingHookClips.riding(Hand.OFF_HAND);
    assertEquals(GrapplingHookClips.RIDE, play.clip());
    assertEquals(ClipHand.OFF, play.hand());
    assertTrue(play.held());
    for (final JsonObject clip : ShippedClips.bothViewsOf(GrapplingHookClips.RIDE)) {
      assertTrue(clip.get("loop").getAsBoolean());
    }
  }
}
