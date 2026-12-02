package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.block.VaultSwing;
import java.util.List;
import java.util.Optional;
import net.minecraft.sound.SoundEvents;

public final class VaultTravelSounds {

  public static final int TURN_EVERY_TICKS = 12;
  private static final float LANDING_PITCH = 0.6f;

  private VaultTravelSounds() {}

  public static SoundCue turn() {
    return SoundCue.block(DoorSoundEvents.VAULT_TURN, 1.0f, 1.0f);
  }

  public static SoundCue landing(final boolean open) {
    return open
        ? SoundCue.block(DoorSoundEvents.VAULT_SEAT, 1.0f, 1.0f)
        : SoundCue.block(SoundEvents.BLOCK_IRON_DOOR_CLOSE, 1.0f, LANDING_PITCH);
  }

  public static Optional<SoundCue> at(final double progress) {
    return of(VaultSwing.phaseAt(progress));
  }

  public static TravelChange between(final double before, final double now) {
    final VaultSwing.Phase ended = VaultSwing.phaseAt(before);
    final VaultSwing.Phase began = VaultSwing.phaseAt(now);
    return ended == began
        ? TravelChange.NONE
        : new TravelChange(of(ended).stream().toList(), of(began));
  }

  public static List<SoundCue> all() {
    return List.of(VaultSwing.Phase.values()).stream()
        .flatMap(phase -> of(phase).stream())
        .toList();
  }

  private static Optional<SoundCue> of(final VaultSwing.Phase phase) {
    return switch (phase) {
      case WHEEL -> Optional.of(turn());
      case BOLTS -> Optional.of(SoundCue.block(DoorSoundEvents.VAULT_BOLT, 1.0f, 1.0f));
      case PAUSE -> Optional.empty();
      case LEAF -> Optional.of(SoundCue.block(DoorSoundEvents.VAULT_RUMBLE, 1.0f, 1.0f));
    };
  }
}
