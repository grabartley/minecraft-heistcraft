package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.lock.pick.PickPuzzle;
import com.grahambartley.heistcraft.lock.pick.PuzzleEvents;
import com.grahambartley.heistcraft.sound.KitSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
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
