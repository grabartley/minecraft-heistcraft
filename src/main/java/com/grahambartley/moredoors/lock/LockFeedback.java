package com.grahambartley.moredoors.lock;

import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public final class LockFeedback {

  public static final float VOLUME = 0.7f;
  public static final float PITCH = 1.0f;

  private LockFeedback() {}

  public static void give(
      final ServerWorld world,
      final BlockPos pos,
      final PlayerEntity player,
      final LockOutcome outcome) {
    soundFor(outcome)
        .ifPresent(sound -> world.playSound(null, pos, sound, SoundCategory.BLOCKS, VOLUME, PITCH));
    if (player != null && outcome.speaks()) {
      player.sendMessage(Text.translatable(outcome.translationKey()), true);
    }
  }

  static Optional<SoundEvent> soundFor(final LockOutcome outcome) {
    return switch (outcome) {
      case LOCKED, FITTED -> Optional.of(LockSounds.lock());
      case UNLOCKED -> Optional.of(LockSounds.unlock());
      case REFUSED, NO_KEY, NOT_LOCKABLE -> Optional.of(LockSounds.rattle());
      case PASS, ALREADY_FITTED, DISABLED -> Optional.empty();
    };
  }
}
