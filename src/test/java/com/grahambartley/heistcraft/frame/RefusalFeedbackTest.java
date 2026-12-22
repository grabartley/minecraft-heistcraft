package com.grahambartley.heistcraft.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.sound.SoundEvents;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class RefusalFeedbackTest {

  @Test
  @DisplayName("a refusal clicks like a dispenser with nothing to fire")
  void aRefusalClicks() {
    assertEquals(SoundEvents.BLOCK_DISPENSER_FAIL, RefusalFeedback.cue().sound());
  }

  @Test
  @DisplayName("a refusal with nobody to tell does nothing")
  void aRefusalWithNobodyIsHarmless() {
    RefusalFeedback.give(null, RefusalReason.NO_ROOM_TO_SWING);
  }
}
