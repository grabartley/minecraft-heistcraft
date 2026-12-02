package com.grahambartley.heistcraft.knock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.sound.BlockSoundGroup;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class KnockVoiceTest {

  @Test
  @DisplayName("a hollow knock uses the copied block's own hit, pitched below it")
  void aHollowKnockIsTheCopiedBlockLower() {
    final KnockVoice voice = KnockVoice.hollow(BlockSoundGroup.NETHER_BRICKS);

    assertEquals(BlockSoundGroup.NETHER_BRICKS.getHitSound(), voice.sound());
    assertTrue(voice.pitchOf(1.0f) < BlockSoundGroup.NETHER_BRICKS.getPitch());
  }
}
