package com.grahambartley.heistcraft.frame;

import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public final class RefusalFeedback {

  public static final float VOLUME = 0.6f;
  public static final float PITCH = 1.2f;

  private RefusalFeedback() {}

  public static SoundCue cue() {
    return SoundCue.block(SoundEvents.BLOCK_DISPENSER_FAIL, VOLUME, PITCH);
  }

  public static void give(final Entity actor, final RefusalReason reason) {
    if (actor instanceof PlayerEntity player) {
      player.sendMessage(Text.translatable(reason.translationKey()), true);
    }
    if (actor instanceof ServerPlayerEntity player) {
      SoundPlayer.shared().toPlayer(player, cue());
    }
  }
}
