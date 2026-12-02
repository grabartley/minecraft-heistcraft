package com.grahambartley.heistcraft.client.pose;

public record PickPoseFrame(BonePose body, BonePose head, BonePose leftArm, BonePose rightArm) {

  public static final PickPoseFrame REST =
      new PickPoseFrame(BonePose.NEUTRAL, BonePose.NEUTRAL, BonePose.NEUTRAL, BonePose.NEUTRAL);

  public PickPoseFrame {
    body = body == null ? BonePose.NEUTRAL : body;
    head = head == null ? BonePose.NEUTRAL : head;
    leftArm = leftArm == null ? BonePose.NEUTRAL : leftArm;
    rightArm = rightArm == null ? BonePose.NEUTRAL : rightArm;
  }

  public PickPoseFrame lerpTo(final PickPoseFrame target, final float progress) {
    return new PickPoseFrame(
        body.lerpTo(target.body, progress),
        head.lerpTo(target.head, progress),
        leftArm.lerpTo(target.leftArm, progress),
        rightArm.lerpTo(target.rightArm, progress));
  }
}
