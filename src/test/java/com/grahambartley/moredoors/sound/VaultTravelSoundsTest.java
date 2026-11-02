package com.grahambartley.moredoors.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import net.minecraft.sound.SoundEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultTravelSoundsTest {

  private static List<SoundEvent> sounds(final List<SoundCue> cues) {
    return cues.stream().map(SoundCue::sound).toList();
  }

  @Test
  @DisplayName("the rumble belongs to the leaf and nothing plays in the pause")
  void eachPhaseHasItsSound() {
    assertEquals(
        DoorSoundEvents.VAULT_RUMBLE, VaultTravelSounds.at(0.9).map(SoundCue::sound).orElseThrow());
    assertEquals(
        DoorSoundEvents.VAULT_TURN, VaultTravelSounds.at(0.1).map(SoundCue::sound).orElseThrow());
    assertEquals(Optional.empty(), VaultTravelSounds.at(0.4));
  }

  @Test
  @DisplayName("closing, the rumble ends the moment the leaf stops and the handle takes over")
  void closingEndsTheRumbleWhenTheLeafStops() {
    assertEquals(
        List.of(DoorSoundEvents.VAULT_RUMBLE), sounds(VaultTravelSounds.endedBetween(0.43, 0.41)));
  }

  @ParameterizedTest
  @CsvSource({"0.1,0.11", "0.9,0.91", "0.91,0.9"})
  @DisplayName("nothing ends while the swing stays in one phase")
  void nothingEndsInsideAPhase(final double before, final double now) {
    assertTrue(VaultTravelSounds.endedBetween(before, now).isEmpty());
  }

  @Test
  @DisplayName("every travel sound can be cut when the door lands")
  void allCoversEveryTravelSound() {
    assertEquals(
        List.of(
            DoorSoundEvents.VAULT_TURN, DoorSoundEvents.VAULT_BOLT, DoorSoundEvents.VAULT_RUMBLE),
        sounds(VaultTravelSounds.all()));
  }
}
