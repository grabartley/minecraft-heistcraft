package com.grahambartley.heistcraft.vault.kit.hook;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.shared.animation.api.Clip;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.ClipHand;
import com.grahambartley.shared.animation.api.ClipPlay;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

public final class GrapplingHookClips {

  private static final Identifier SET = Identifier.of(HeistCraft.MOD_ID, "grappling_hook");
  public static final Clip FIRE = new Clip(SET, "fire");
  public static final Clip RIDE = new Clip(SET, "ride");
  private static final int RIDE_BLEND_IN = 2;
  private static final int BLEND_OUT = 4;

  private GrapplingHookClips() {}

  static ClipPlay firing(final Hand hand) {
    return ClipPlay.once(FIRE, ClipChannel.ACTION)
        .blending(ClipPlay.MIN_BLEND, BLEND_OUT)
        .followingLook()
        .with(clipHand(hand));
  }

  static ClipPlay riding(final Hand hand) {
    return ClipPlay.held(RIDE, ClipChannel.POSE)
        .blending(RIDE_BLEND_IN, BLEND_OUT)
        .followingLook()
        .with(clipHand(hand));
  }

  private static ClipHand clipHand(final Hand hand) {
    return hand == Hand.MAIN_HAND ? ClipHand.MAIN : ClipHand.OFF;
  }
}
