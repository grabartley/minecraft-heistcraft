package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.block.RisingDoorBlock;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import java.util.Optional;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class RisingDoorSounds {

  public static final float PITCH_SPREAD = 0.1f;

  private RisingDoorSounds() {}

  public static Optional<PanelSound> dueAt(
      final SlideMotion motion, final long now, final int travelEveryTicks) {
    if (motion.fullTravelTicks() == 0.0) {
      return Optional.empty();
    }
    if (!motion.settledAt(now)) {
      return (now - motion.startTick()) % travelEveryTicks == 0
          ? Optional.of(PanelSound.TRAVEL)
          : Optional.empty();
    }
    if (motion.settledAt(now - 1)) {
      return Optional.empty();
    }
    return Optional.of(motion.open() ? PanelSound.STOWED : PanelSound.SHUT);
  }

  public static BlockPos heardFrom(final DoorStructure structure, final PanelSound sound) {
    return structure.posAt(
        (structure.width() - 1) / 2, sound.heardFromTheTop() ? structure.height() - 1 : 0);
  }

  public static void play(
      final ServerWorld world,
      final DoorStructure structure,
      final SlideMotion motion,
      final long now) {
    if (!(world.getBlockState(structure.origin()).getBlock() instanceof RisingDoorBlock block)) {
      return;
    }
    final PanelSounds sounds = block.panelSounds();
    dueAt(motion, now, sounds.travelEveryTicks())
        .ifPresent(
            sound ->
                SoundPlayer.shared()
                    .atBlock(
                        world,
                        heardFrom(structure, sound),
                        SoundCue.block(
                            sounds.soundOf(sound),
                            1.0f,
                            1.0f + (world.getRandom().nextFloat() - 0.5f) * PITCH_SPREAD)));
  }
}
