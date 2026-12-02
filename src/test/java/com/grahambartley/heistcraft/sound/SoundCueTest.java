package com.grahambartley.heistcraft.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class SoundCueTest {

  private static final SoundEvent KNOCK = SoundEvent.of(Identifier.of("heistcraft", "knock"));

  @Test
  @DisplayName("a block sound plays in the blocks mixer across the reach of a vanilla block sound")
  void aBlockSoundReachesLikeVanilla() {
    assertEquals(
        new SoundCue(KNOCK, SoundCategory.BLOCKS, 0.7f, 1.2f, 16),
        SoundCue.block(KNOCK, 0.7f, 1.2f));
  }

  @Test
  @DisplayName("reach and mixer can each be changed without touching the rest")
  void reachAndMixerChangeAlone() {
    final SoundCue cue = SoundCue.block(KNOCK, 0.7f, 1.2f);

    assertEquals(new SoundCue(KNOCK, SoundCategory.BLOCKS, 0.7f, 1.2f, 40), cue.reaching(40));
    assertEquals(
        new SoundCue(KNOCK, SoundCategory.PLAYERS, 0.7f, 1.2f, 16), cue.in(SoundCategory.PLAYERS));
  }

  @Test
  @DisplayName("a cue nobody could hear, or with nothing to play, is refused")
  void refusesAnUnplayableCue() {
    assertThrows(IllegalArgumentException.class, () -> SoundCue.block(KNOCK, 1f, 1f).reaching(0));
    assertThrows(
        IllegalArgumentException.class, () -> new SoundCue(null, SoundCategory.BLOCKS, 1f, 1f, 16));
    assertThrows(IllegalArgumentException.class, () -> new SoundCue(KNOCK, null, 1f, 1f, 16));
  }
}
