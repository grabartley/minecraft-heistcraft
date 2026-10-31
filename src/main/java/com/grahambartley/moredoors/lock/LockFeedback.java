package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.sound.ModSounds;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public final class LockFeedback {

  public static final float VOLUME = 0.7f;
  public static final float PITCH = 1.0f;
  public static final float SET_PITCH = 1.6f;
  public static final float JOLT_VOLUME = 0.5f;
  public static final float OVERSET_PITCH = 1.3f;
  public static final float DROPPED_PITCH = 0.8f;
  public static final String PROGRESS_KEY = "more-doors.lock.feedback.pick_progress";

  private LockFeedback() {}

  public static void give(
      final ServerWorld world,
      final BlockPos pos,
      final PlayerEntity player,
      final LockOutcome outcome) {
    soundFor(outcome)
        .ifPresent(
            sound -> {
              final SoundCue cue = SoundCue.block(sound, VOLUME, PITCH);
              if (isHeardOnlyByTheActor(outcome) && player instanceof ServerPlayerEntity actor) {
                SoundPlayer.shared().toPlayer(actor, cue);
              } else {
                SoundPlayer.shared().atBlock(world, pos, cue);
              }
            });
    if (player != null && outcome.speaks()) {
      player.sendMessage(Text.translatable(outcome.translationKey()), true);
    }
  }

  static boolean isHeardOnlyByTheActor(final LockOutcome outcome) {
    return outcome == LockOutcome.ALREADY_FITTED || outcome == LockOutcome.DISABLED;
  }

  public static void scrape(final ServerWorld world, final BlockPos pos) {
    SoundPlayer.shared().atBlock(world, pos, SoundCue.block(ModSounds.pick(), VOLUME, PITCH));
  }

  public static void pinMoved(final ServerWorld world, final BlockPos pos, final PickEvent event) {
    pinSound(event).ifPresent(cue -> SoundPlayer.shared().atBlock(world, pos, cue));
  }

  static Optional<SoundCue> pinSound(final PickEvent event) {
    return switch (event) {
      case SET -> Optional.of(SoundCue.block(ModSounds.pick(), VOLUME, SET_PITCH));
      case OVERSET -> Optional.of(SoundCue.block(ModSounds.rattle(), JOLT_VOLUME, OVERSET_PITCH));
      case DROPPED -> Optional.of(SoundCue.block(ModSounds.rattle(), JOLT_VOLUME, DROPPED_PITCH));
      case NONE -> Optional.empty();
    };
  }

  public static void progress(final PlayerEntity player, final int percent) {
    if (player != null) {
      player.sendMessage(Text.translatable(PROGRESS_KEY, percent), true);
    }
  }

  static Optional<SoundEvent> soundFor(final LockOutcome outcome) {
    return switch (outcome) {
      case LOCKED, FITTED -> Optional.of(ModSounds.lock());
      case UNLOCKED, PICKED -> Optional.of(ModSounds.unlock());
      case REFUSED,
              NO_KEY,
              NOT_LOCKABLE,
              PICK_UNPICKABLE,
              PICK_GIVEN_UP,
              ALREADY_FITTED,
              DISABLED ->
          Optional.of(ModSounds.rattle());
      case PICKING -> Optional.of(ModSounds.pick());
      case PICK_BROKEN -> Optional.of(ModSounds.pickBreak());
      case PASS, BUSY -> Optional.empty();
    };
  }
}
