package com.grahambartley.heistcraft.vault.kit.glass;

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

class GlassCutClipsTest {

  @Test
  @DisplayName("the cutting clip is held in the hand with the cutter and loops")
  void cuttingIsHeldAndLoops() throws IOException {
    final ClipPlay play = GlassCutClips.cutting(Hand.OFF_HAND, 160);
    assertEquals(GlassCutClips.CUT, play.clip());
    assertEquals(ClipHand.OFF, play.hand());
    assertTrue(play.held());
    for (final JsonObject clip : ShippedClips.bothViewsOf(GlassCutClips.CUT)) {
      assertTrue(clip.get("loop").getAsBoolean());
      assertEquals(GlassCutRules.GLASS_TICKS / 20.0, clip.get("animation_length").getAsDouble());
    }
  }

  @Test
  @DisplayName("the glass is lifted away once")
  void liftingPlaysOnce() throws IOException {
    final ClipPlay play = GlassCutClips.lifting(Hand.MAIN_HAND);
    assertEquals(GlassCutClips.LIFT, play.clip());
    assertEquals(ClipHand.MAIN, play.hand());
    assertFalse(play.held());
    for (final JsonObject clip : ShippedClips.bothViewsOf(GlassCutClips.LIFT)) {
      assertFalse(clip.has("loop") && clip.get("loop").getAsBoolean());
    }
  }
}
