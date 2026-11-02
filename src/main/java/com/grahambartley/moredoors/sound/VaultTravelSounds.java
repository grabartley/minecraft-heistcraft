package com.grahambartley.moredoors.sound;

import com.grahambartley.moredoors.block.VaultSwing;
import java.util.List;
import java.util.Optional;

public final class VaultTravelSounds {

  private VaultTravelSounds() {}

  public static Optional<SoundCue> at(final double progress) {
    return of(VaultSwing.phaseAt(progress));
  }

  public static List<SoundCue> endedBetween(final double before, final double now) {
    final VaultSwing.Phase ended = VaultSwing.phaseAt(before);
    return ended == VaultSwing.phaseAt(now) ? List.of() : of(ended).stream().toList();
  }

  public static List<SoundCue> all() {
    return List.of(VaultSwing.Phase.values()).stream()
        .flatMap(phase -> of(phase).stream())
        .toList();
  }

  private static Optional<SoundCue> of(final VaultSwing.Phase phase) {
    return switch (phase) {
      case WHEEL -> Optional.of(SoundCue.block(DoorSoundEvents.VAULT_TURN, 1.0f, 1.0f));
      case BOLTS -> Optional.of(SoundCue.block(DoorSoundEvents.VAULT_BOLT, 1.0f, 1.0f));
      case PAUSE -> Optional.empty();
      case LEAF -> Optional.of(SoundCue.block(DoorSoundEvents.VAULT_RUMBLE, 1.0f, 1.0f));
    };
  }
}
