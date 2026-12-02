package com.grahambartley.heistcraft.client.pose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import net.minecraft.client.model.ModelPart;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickPoseApplierTest {

  private static ModelPart part() {
    return new ModelPart(List.of(), Map.of());
  }

  @Test
  @DisplayName("every bone of the frame lands on its model part, in radians")
  void writesEveryBoneInRadians() {
    final ModelPart body = part();
    final ModelPart head = part();
    final ModelPart rightArm = part();
    final ModelPart leftArm = part();
    final PickPoseFrame frame =
        new PickPoseFrame(
            new BonePose(8.0f, 1.0f, 2.0f),
            new BonePose(22.0f, -4.0f, 0.0f),
            new BonePose(-72.0f, 12.0f, 4.0f),
            new BonePose(-90.0f, -5.0f, 8.0f));

    PickPoseApplier.apply(frame, body, head, rightArm, leftArm);

    assertEquals(Math.toRadians(8.0), body.pitch, 0.0001);
    assertEquals(Math.toRadians(2.0), body.roll, 0.0001);
    assertEquals(Math.toRadians(22.0), head.pitch, 0.0001);
    assertEquals(Math.toRadians(-4.0), head.yaw, 0.0001);
    assertEquals(Math.toRadians(-90.0), rightArm.pitch, 0.0001);
    assertEquals(Math.toRadians(-72.0), leftArm.pitch, 0.0001);
    assertEquals(Math.toRadians(12.0), leftArm.yaw, 0.0001);
  }

  @Test
  @DisplayName("the pose replaces whatever vanilla posed, rather than adding to it")
  void overwritesTheVanillaPose() {
    final ModelPart rightArm = part();
    rightArm.setAngles(1.0f, 1.0f, 1.0f);

    PickPoseApplier.apply(PickPoseFrame.REST, part(), part(), rightArm, part());

    assertEquals(0.0f, rightArm.pitch, 0.0001f);
    assertEquals(0.0f, rightArm.yaw, 0.0001f);
    assertEquals(0.0f, rightArm.roll, 0.0001f);
  }
}
