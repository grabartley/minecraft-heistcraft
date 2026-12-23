package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.advancement.LockAdvancements;
import com.grahambartley.heistcraft.lock.pick.Lockpicks;
import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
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
  public static final float STUCK_VOLUME = 0.5f;
  public static final float STUCK_PITCH = 1.3f;
  public static final String PROGRESS_KEY = "heistcraft.lock.feedback.pick_progress";

  private LockFeedback() {}

  public static void give(
      final ServerWorld world,
      final BlockPos pos,
      final PlayerEntity player,
      final LockOutcome outcome) {
    soundFor(outcome)
        .filter(sound -> outcome != LockOutcome.PICKING || Lockpicks.scrapes(player))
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
    LockAdvancements.credit(world, pos, player, outcome);
  }

  static boolean isHeardOnlyByTheActor(final LockOutcome outcome) {
    return outcome == LockOutcome.ALREADY_FITTED
        || outcome == LockOutcome.BUILT_IN
        || outcome == LockOutcome.DISABLED;
  }

  public static void scrape(
      final ServerWorld world, final BlockPos pos, final PlayerEntity picker) {
    if (Lockpicks.scrapes(picker)) {
      SoundPlayer.shared().atBlock(world, pos, SoundCue.block(ModSounds.pick(), VOLUME, PITCH));
      LockUseEvents.SCRAPED.invoker().onScraped(world, pos, picker);
    }
  }

  public static void stuck(final ServerWorld world, final BlockPos pos) {
    SoundPlayer.shared().atBlock(world, pos, stuckSound());
  }

  public static void halfPicked(final ServerWorld world, final BlockPos pos) {
    SoundPlayer.shared().atBlock(world, pos, SoundCue.block(ModSounds.lock(), VOLUME, PITCH));
  }

  static SoundCue stuckSound() {
    return SoundCue.block(ModSounds.rattle(), STUCK_VOLUME, STUCK_PITCH);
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
              WORKED_BY_A_LEVER,
              PICK_UNPICKABLE,
              PICK_GIVEN_UP,
              ALREADY_FITTED,
              BUILT_IN,
              DISABLED,
              SEALED,
              BOX_LOCKED,
              TWIN_LOCKED,
              SEAL_UNPICKABLE ->
          Optional.of(ModSounds.rattle());
      case PICKING -> Optional.of(ModSounds.pick());
      case PICK_BROKEN -> Optional.of(ModSounds.pickBreak());
      case PASS, BUSY -> Optional.empty();
    };
  }
}
