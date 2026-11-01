package com.grahambartley.moredoors.client.render.enemy;

import com.grahambartley.moredoors.vault.enemy.CountingOrderEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public abstract class CountingOrderModel<T extends CountingOrderEntity> extends EntityModel<T> {

  protected final ModelPart head;
  protected final ModelPart body;
  protected final ModelPart rightArm;
  protected final ModelPart leftArm;
  protected final ModelPart rightLeg;
  protected final ModelPart leftLeg;
  private final ModelPart root;

  protected CountingOrderModel(final ModelPart root) {
    this.root = root;
    head = root.getChild("head");
    body = root.getChild("body");
    rightArm = root.getChild("right_arm");
    leftArm = root.getChild("left_arm");
    rightLeg = root.getChild("right_leg");
    leftLeg = root.getChild("left_leg");
  }

  @Override
  public final void setAngles(
      final T entity,
      final float limbAngle,
      final float limbDistance,
      final float age,
      final float headYaw,
      final float headPitch) {
    root.traverse().forEach(ModelPart::resetTransform);
    head.yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
    head.pitch = headPitch * MathHelper.RADIANS_PER_DEGREE;
    rightLeg.pitch = GaitCurves.stride(limbAngle, limbDistance);
    leftLeg.pitch = -GaitCurves.stride(limbAngle, limbDistance);
    rightArm.pitch = -GaitCurves.armStride(limbAngle, limbDistance);
    leftArm.pitch = GaitCurves.armStride(limbAngle, limbDistance);
    pose(entity, limbAngle, limbDistance, age);
  }

  protected abstract void pose(T entity, float limbAngle, float limbDistance, float age);

  @Override
  public final void render(
      final MatrixStack matrices,
      final VertexConsumer vertices,
      final int light,
      final int overlay,
      final int color) {
    root.render(matrices, vertices, light, overlay, color);
  }
}
