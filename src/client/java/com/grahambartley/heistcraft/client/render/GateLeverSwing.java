package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.animation.DoorTravelTime;
import com.grahambartley.heistcraft.animation.MotionClip;
import com.grahambartley.heistcraft.animation.MotionClips;

public final class GateLeverSwing {

  public static final String CLIP = "gate_lever";
  public static final float THROW_DEGREES = 32.0f;

  private GateLeverSwing() {}

  public static float tiltDegrees(final boolean raised, final double ticksSinceSwing) {
    final MotionClip clip = MotionClips.named(CLIP);
    final float target = raised ? THROW_DEGREES : -THROW_DEGREES;
    final double moved = clip.fractionAt(ticksSinceSwing / DoorTravelTime.ticks(clip));
    return (float) (-target + 2.0 * target * moved);
  }
}
