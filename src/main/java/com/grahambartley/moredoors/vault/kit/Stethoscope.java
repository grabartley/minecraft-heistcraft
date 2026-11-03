package com.grahambartley.moredoors.vault.kit;

import com.grahambartley.moredoors.lock.pick.PickPuzzle;
import com.grahambartley.moredoors.lock.pick.PuzzleEvents;
import com.grahambartley.moredoors.sound.KitSoundEvents;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.network.ServerPlayerEntity;

public final class Stethoscope {

  private static final float VOLUME = 0.5f;
  private static final float PITCH = 1.0f;
  private static final StethoscopeEar EAR = new StethoscopeEar();

  private Stethoscope() {}

  static void register() {
    PuzzleEvents.PICK_MOVED.register(Stethoscope::onPickMoved);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> EAR.clear());
  }

  private static void onPickMoved(
      final ServerPlayerEntity picker, final PickPuzzle puzzle, final int angle) {
    if (picker.getOffHandStack().isOf(VaultKit.stethoscope())
        && EAR.hears(
            picker.getUuid(), puzzle.sweetSpot(), angle, picker.getServerWorld().getTime())) {
      SoundPlayer.shared()
          .toPlayer(picker, SoundCue.block(KitSoundEvents.STETHOSCOPE_CLICK, VOLUME, PITCH));
    }
  }
}
