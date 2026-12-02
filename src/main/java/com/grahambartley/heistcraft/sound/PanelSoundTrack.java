package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.SlideMotion;
import java.util.Optional;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class PanelSoundTrack {

  public static final float PITCH_SPREAD = 0.1f;

  private PanelSoundTrack() {}

  public static Optional<PanelMoment> dueAt(
      final SlideMotion motion, final long now, final int travelEveryTicks) {
    if (motion.fullTravelTicks() == 0.0) {
      return now == motion.startTick() && motion.from() != motion.target()
          ? Optional.of(endOf(motion))
          : Optional.empty();
    }
    if (!motion.settledAt(now)) {
      return (now - motion.startTick()) % travelEveryTicks == 0
          ? Optional.of(PanelMoment.TRAVEL)
          : Optional.empty();
    }
    if (motion.settledAt(now - 1)) {
      return Optional.empty();
    }
    return Optional.of(endOf(motion));
  }

  private static PanelMoment endOf(final SlideMotion motion) {
    return motion.open() ? PanelMoment.STOWED : PanelMoment.SHUT;
  }

  public static BlockPos heardFrom(final DoorStructure structure, final PanelMoment sound) {
    return structure.posAt(
        (structure.width() - 1) / 2, sound.heardFromTheTop() ? structure.height() - 1 : 0);
  }

  public static void play(
      final ServerWorld world,
      final DoorStructure structure,
      final PanelSoundSet sounds,
      final SlideMotion motion,
      final long now) {
    dueAt(motion, now, sounds.travelEveryTicks())
        .ifPresent(
            moment ->
                SoundPlayer.shared()
                    .atBlock(
                        world,
                        heardFrom(structure, moment),
                        SoundCue.block(
                            sounds.soundOf(moment),
                            1.0f,
                            1.0f + (world.getRandom().nextFloat() - 0.5f) * PITCH_SPREAD)));
  }
}
