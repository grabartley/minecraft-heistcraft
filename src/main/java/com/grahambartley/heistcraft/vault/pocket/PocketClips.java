package com.grahambartley.heistcraft.vault.pocket;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.shared.animation.api.Clip;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.ClipHand;
import com.grahambartley.shared.animation.api.ClipPlay;
import net.minecraft.util.Identifier;

final class PocketClips {

  private static final Identifier SET = Identifier.of(HeistCraft.MOD_ID, "pickpocket");
  static final Clip MAIN_HAND = new Clip(SET, "pickpocket");
  static final Clip OFF_HAND = new Clip(SET, "pickpocket_off_hand");
  private static final int BLEND_TICKS = 4;

  private PocketClips() {}

  static ClipPlay reaching(final boolean mainHandFree) {
    return ClipPlay.held(mainHandFree ? MAIN_HAND : OFF_HAND, ClipChannel.POSE)
        .blending(BLEND_TICKS, BLEND_TICKS)
        .with(mainHandFree ? ClipHand.MAIN : ClipHand.OFF);
  }

  static boolean isOne(final Clip clip) {
    return clip.equals(MAIN_HAND) || clip.equals(OFF_HAND);
  }
}
