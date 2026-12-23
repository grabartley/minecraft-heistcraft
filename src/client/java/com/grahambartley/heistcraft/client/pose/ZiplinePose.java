package com.grahambartley.heistcraft.client.pose;

import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.math.MathHelper;

public final class ZiplinePose {

  private static final float ARMS_IN = 0.12f;
  private static final float TRAIL = 0.18f;
  private static final float SWAY = 0.08f;
  private static final float SWAY_SPEED = 0.35f;
  private static final float APART = 0.05f;

  private ZiplinePose() {}

  public static void applyTo(final PlayerEntityModel<?> model, final float animationProgress) {
    final float sway = MathHelper.sin(animationProgress * SWAY_SPEED) * SWAY;
    model.rightArm.setAngles(MathHelper.PI, 0.0f, ARMS_IN);
    model.leftArm.setAngles(MathHelper.PI, 0.0f, -ARMS_IN);
    model.rightLeg.setAngles(TRAIL + sway, 0.0f, APART);
    model.leftLeg.setAngles(TRAIL - sway, 0.0f, -APART);
    model.rightSleeve.copyTransform(model.rightArm);
    model.leftSleeve.copyTransform(model.leftArm);
    model.rightPants.copyTransform(model.rightLeg);
    model.leftPants.copyTransform(model.leftLeg);
  }
}
