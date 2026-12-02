package com.grahambartley.heistcraft.client.pose;

import net.minecraft.client.model.ModelPart;

public final class PickPoseApplier {

  private PickPoseApplier() {}

  public static void apply(
      final PickPoseFrame frame,
      final ModelPart body,
      final ModelPart head,
      final ModelPart rightArm,
      final ModelPart leftArm) {
    angle(body, frame.body());
    angle(head, frame.head());
    angle(rightArm, frame.rightArm());
    angle(leftArm, frame.leftArm());
  }

  private static void angle(final ModelPart part, final BonePose pose) {
    part.setAngles(
        (float) Math.toRadians(pose.pitch()),
        (float) Math.toRadians(pose.yaw()),
        (float) Math.toRadians(pose.roll()));
  }
}
