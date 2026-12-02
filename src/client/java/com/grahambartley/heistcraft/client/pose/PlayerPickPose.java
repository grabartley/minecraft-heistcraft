package com.grahambartley.heistcraft.client.pose;

import net.minecraft.client.render.entity.model.PlayerEntityModel;

public final class PlayerPickPose {

  private PlayerPickPose() {}

  public static void applyTo(final PlayerEntityModel<?> model, final float animationProgress) {
    PickPoseApplier.apply(
        PickPoseTracks.lockpickPose().poseAt(animationProgress),
        model.body,
        model.head,
        model.rightArm,
        model.leftArm);
    model.hat.copyTransform(model.head);
    model.jacket.copyTransform(model.body);
    model.rightSleeve.copyTransform(model.rightArm);
    model.leftSleeve.copyTransform(model.leftArm);
  }
}
