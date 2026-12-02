package com.grahambartley.heistcraft.client.pose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlayerPickPoseTest {

  private static PlayerEntityModel<net.minecraft.entity.LivingEntity> model() {
    return new PlayerEntityModel<>(
        TexturedModelData.of(PlayerEntityModel.getTexturedModelData(Dilation.NONE, false), 64, 64)
            .createModel(),
        false);
  }

  @Test
  @DisplayName("the shipped pose lands on the player's own arms, head and body")
  void posesThePlayerModel() {
    final PlayerEntityModel<net.minecraft.entity.LivingEntity> model = model();

    PlayerPickPose.applyTo(model, 0.0f);

    assertEquals(
        (float) Math.toRadians(PickPoseTracks.lockpickPose().poseAt(0.0f).rightArm().pitch()),
        model.rightArm.pitch,
        0.0001f);
    assertNotEquals(0.0f, model.head.pitch);
  }

  @Test
  @DisplayName("the worn layers follow the limbs they sit on, so a jacket does not stay behind")
  void carriesTheWornLayersWithTheLimbs() {
    final PlayerEntityModel<net.minecraft.entity.LivingEntity> model = model();

    PlayerPickPose.applyTo(model, 6.0f);

    assertEquals(model.rightArm.pitch, model.rightSleeve.pitch, 0.0001f);
    assertEquals(model.leftArm.pitch, model.leftSleeve.pitch, 0.0001f);
    assertEquals(model.body.pitch, model.jacket.pitch, 0.0001f);
    assertEquals(model.head.pitch, model.hat.pitch, 0.0001f);
  }

  @Test
  @DisplayName("the pose advances with the animation clock rather than standing still")
  void advancesWithTheClock() {
    final PlayerEntityModel<net.minecraft.entity.LivingEntity> early = model();
    final PlayerEntityModel<net.minecraft.entity.LivingEntity> later = model();

    PlayerPickPose.applyTo(early, 0.0f);
    PlayerPickPose.applyTo(later, 6.0f);

    assertNotEquals(early.rightArm.pitch, later.rightArm.pitch);
  }
}
