package com.grahambartley.heistcraft.client.pose;

public record BonePose(float pitch, float yaw, float roll) {

  public static final BonePose NEUTRAL = new BonePose(0.0f, 0.0f, 0.0f);

  public BonePose lerpTo(final BonePose target, final float progress) {
    final float clamped = Math.clamp(progress, 0.0f, 1.0f);
    return new BonePose(
        pitch + (target.pitch - pitch) * clamped,
        yaw + (target.yaw - yaw) * clamped,
        roll + (target.roll - roll) * clamped);
  }
}
