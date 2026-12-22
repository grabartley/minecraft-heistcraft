package com.grahambartley.heistcraft.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Optional;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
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
  @DisplayName("closing, the rumble ends the moment the leaf stops")
  void closingEndsTheRumbleWhenTheLeafStops() {
    final TravelChange change = VaultTravelSounds.between(0.43, 0.41);
    assertEquals(List.of(DoorSoundEvents.VAULT_RUMBLE), sounds(change.ended()));
    assertEquals(Optional.empty(), change.began());
  }

  @Test
  @DisplayName("each phase's sound starts the moment that phase begins")
  void aPhaseStartsItsSoundAtOnce() {
    final TravelChange change = VaultTravelSounds.between(0.25, 0.27);
    assertEquals(List.of(DoorSoundEvents.VAULT_TURN), sounds(change.ended()));
    assertEquals(DoorSoundEvents.VAULT_BOLT, change.began().map(SoundCue::sound).orElseThrow());
  }

  @ParameterizedTest
  @CsvSource({"0.1,0.11", "0.9,0.91", "0.91,0.9"})
  @DisplayName("nothing ends while the swing stays in one phase")
  void nothingEndsInsideAPhase(final double before, final double now) {
    assertEquals(TravelChange.NONE, VaultTravelSounds.between(before, now));
  }

  @Test
  @DisplayName("every travel sound can be cut when the door lands")
  void allCoversEveryTravelSound() {
    assertEquals(
        List.of(
            DoorSoundEvents.VAULT_TURN, DoorSoundEvents.VAULT_BOLT, DoorSoundEvents.VAULT_RUMBLE),
        sounds(VaultTravelSounds.all()));
  }

  @Test
  @DisplayName("a door seats when it opens and clangs at a low pitch when it shuts")
  void landingDependsOnTheWayItMoved() {
    assertEquals(DoorSoundEvents.VAULT_SEAT, VaultTravelSounds.landing(true).sound());
    assertEquals(SoundEvents.BLOCK_IRON_DOOR_CLOSE, VaultTravelSounds.landing(false).sound());
    assertEquals(0.6f, VaultTravelSounds.landing(false).pitch());
  }

  @Test
  @DisplayName("the wheel phase plays the same turn the door plays as it travels")
  void wheelPlaysTheTurn() {
    assertEquals(VaultTravelSounds.turn(), VaultTravelSounds.at(0.0).orElseThrow());
  }
}
