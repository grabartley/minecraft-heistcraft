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
  public static final String PROGRESS_KEY = "more-doors.lock.feedback.pick_progress";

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

  public static void scrape(final ServerWorld world, final BlockPos pos) {
    world.playSound(null, pos, LockSounds.pick(), SoundCategory.BLOCKS, VOLUME, PITCH);
  }

  public static void progress(final PlayerEntity player, final int percent) {
    if (player != null) {
      player.sendMessage(Text.translatable(PROGRESS_KEY, percent), true);
    }
  }

  static Optional<SoundEvent> soundFor(final LockOutcome outcome) {
    return switch (outcome) {
      case LOCKED, FITTED -> Optional.of(LockSounds.lock());
      case UNLOCKED, PICKED -> Optional.of(LockSounds.unlock());
      case REFUSED, NO_KEY, NOT_LOCKABLE, PICK_UNPICKABLE, PICK_GIVEN_UP ->
          Optional.of(LockSounds.rattle());
      case PICKING -> Optional.of(LockSounds.pick());
      case PICK_BROKEN -> Optional.of(LockSounds.pickBreak());
      case PASS, BUSY, ALREADY_FITTED, DISABLED -> Optional.empty();
    };
  }
}
