package com.grahambartley.heistcraft.sound;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class PanelSoundSetTest {

  private static final SoundEvent TRAVEL = SoundEvents.BLOCK_CHAIN_STEP;
  private static final SoundEvent SHUT = SoundEvents.BLOCK_IRON_DOOR_CLOSE;
  private static final SoundEvent STOWED = SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE;

  @Test
  @DisplayName("each part of a panel's travel plays its own sound")
  void eachPartPlaysItsOwnSound() {
    final PanelSoundSet sounds = new PanelSoundSet(TRAVEL, 4, SHUT, STOWED);

    assertSame(TRAVEL, sounds.soundOf(PanelMoment.TRAVEL));
    assertSame(SHUT, sounds.soundOf(PanelMoment.SHUT));
    assertSame(STOWED, sounds.soundOf(PanelMoment.STOWED));
  }

  @Test
  @DisplayName("a travel sound cannot repeat faster than once a tick")
  void aTravelSoundRepeatsAtMostOnceATick() {
    assertThrows(IllegalArgumentException.class, () -> new PanelSoundSet(TRAVEL, 0, SHUT, STOWED));
  }

  @Test
  @DisplayName("every part of the travel needs a sound")
  void everyPartNeedsASound() {
    assertThrows(IllegalArgumentException.class, () -> new PanelSoundSet(TRAVEL, 4, null, STOWED));
  }
}
