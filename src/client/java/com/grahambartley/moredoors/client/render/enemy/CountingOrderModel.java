package com.grahambartley.moredoors.client.render.enemy;

import com.grahambartley.moredoors.vault.enemy.CountingOrderEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

public abstract class CountingOrderModel<T extends CountingOrderEntity>
    extends SinglePartEntityModel<T> {

  protected final ModelPart head;
  protected final ModelPart body;
  protected final ModelPart rightArm;
  protected final ModelPart leftArm;
  protected final ModelPart rightLeg;
  protected final ModelPart leftLeg;
  private final ModelPart root;

  protected CountingOrderModel(final ModelPart root) {
    this(root, root);
  }

  protected CountingOrderModel(final ModelPart root, final ModelPart limbs) {
    this.root = root;
    head = limbs.getChild("head");
    body = limbs.getChild("body");
    rightArm = limbs.getChild("right_arm");
    leftArm = limbs.getChild("left_arm");
    rightLeg = limbs.getChild("right_leg");
    leftLeg = limbs.getChild("left_leg");
  }

  @Override
  public final ModelPart getPart() {
    return root;
  }

  public boolean authorsItsDeath() {
    return false;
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
    gait(limbAngle, limbDistance);
    pose(entity, limbAngle, limbDistance, age);
  }

  protected void gait(final float limbAngle, final float limbDistance) {
    rightLeg.pitch = GaitCurves.stride(limbAngle, limbDistance);
    leftLeg.pitch = -GaitCurves.stride(limbAngle, limbDistance);
    rightArm.pitch = -GaitCurves.armStride(limbAngle, limbDistance);
    leftArm.pitch = GaitCurves.armStride(limbAngle, limbDistance);
  }

  protected abstract void pose(T entity, float limbAngle, float limbDistance, float age);
}
