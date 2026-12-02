package com.grahambartley.heistcraft.client.pose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickPoseFrameTest {

  private static final PickPoseFrame START =
      new PickPoseFrame(
          new BonePose(8.0f, 0.0f, 0.0f),
          new BonePose(20.0f, 0.0f, 0.0f),
          new BonePose(-70.0f, 10.0f, 0.0f),
          new BonePose(-80.0f, -10.0f, 0.0f));

  @Test
  @DisplayName("a frame missing a bone leaves that bone alone")
  void missingBonesFallBackToNeutral() {
    final PickPoseFrame frame = new PickPoseFrame(null, null, null, null);

    assertEquals(PickPoseFrame.REST, frame);
  }

  @Test
  @DisplayName("a frame lerps every bone together")
  void lerpsEveryBoneTogether() {
    final PickPoseFrame result = START.lerpTo(PickPoseFrame.REST, 0.5f);

    assertEquals(4.0f, result.body().pitch(), 0.001f);
    assertEquals(10.0f, result.head().pitch(), 0.001f);
    assertEquals(-35.0f, result.leftArm().pitch(), 0.001f);
    assertEquals(-5.0f, result.rightArm().yaw(), 0.001f);
  }

  @Test
  @DisplayName("a full lerp lands on the target frame")
  void aFullLerpLandsOnTheTarget() {
    assertEquals(PickPoseFrame.REST, START.lerpTo(PickPoseFrame.REST, 1.0f));
  }
}
