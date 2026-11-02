package com.grahambartley.moredoors.sound;

import com.grahambartley.moredoors.block.VaultSwing;
import java.util.Optional;

public final class VaultTravelSounds {

  private VaultTravelSounds() {}

  public static Optional<SoundCue> at(final double progress) {
    return switch (VaultSwing.phaseAt(progress)) {
      case WHEEL -> Optional.of(SoundCue.block(DoorSoundEvents.VAULT_TURN, 1.0f, 1.0f));
      case BOLTS -> Optional.of(SoundCue.block(DoorSoundEvents.VAULT_BOLT, 1.0f, 1.0f));
      case PAUSE -> Optional.empty();
      case LEAF -> Optional.of(SoundCue.block(DoorSoundEvents.VAULT_RUMBLE, 1.0f, 1.0f));
    };
  }
}
