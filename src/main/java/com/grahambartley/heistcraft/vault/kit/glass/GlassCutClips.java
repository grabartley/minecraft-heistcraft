package com.grahambartley.heistcraft.vault.kit.glass;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.shared.animation.api.Clip;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.ClipHand;
import com.grahambartley.shared.animation.api.ClipPlay;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

public final class GlassCutClips {

  private static final Identifier SET = Identifier.of(HeistCraft.MOD_ID, "glass");
  public static final Clip CUT = new Clip(SET, "cut");
  public static final Clip LIFT = new Clip(SET, "lift");
  private static final int BLEND_TICKS = 3;

  private GlassCutClips() {}

  static ClipPlay cutting(final Hand hand, final int ticks) {
    return ClipPlay.held(CUT, ClipChannel.ACTION)
        .blending(BLEND_TICKS, BLEND_TICKS)
        .lasting(ticks)
        .followingLook()
        .with(clipHand(hand));
  }

  static ClipPlay lifting(final Hand hand) {
    return ClipPlay.once(LIFT, ClipChannel.ACTION)
        .blending(ClipPlay.MIN_BLEND, BLEND_TICKS)
        .followingLook()
        .with(clipHand(hand));
  }

  private static ClipHand clipHand(final Hand hand) {
    return hand == Hand.MAIN_HAND ? ClipHand.MAIN : ClipHand.OFF;
  }
}
