package com.grahambartley.moredoors.client.render.enemy;

import com.grahambartley.moredoors.vault.enemy.ClerkEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

public final class ClerkModel extends CountingOrderModel<ClerkEntity> {

  private final ModelPart quill;

  public ClerkModel(final ModelPart root) {
    super(root);
    quill = head.getChild("quill");
  }

  public static TexturedModelData getTexturedModelData() {
    ModelData modelData = new ModelData();
    ModelPartData modelPartData = modelData.getRoot();
    ModelPartData head =
        modelPartData.addChild(
            "head",
            ModelPartBuilder.create()
                .uv(86, 0)
                .cuboid(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new Dilation(0.0F))
                .uv(69, 51)
                .cuboid(-1.0F, -5.0F, -6.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F))
                .uv(0, 0)
                .cuboid(-5.0F, -10.0F, -5.0F, 10.0F, 2.0F, 10.0F, new Dilation(0.0F))
                .uv(74, 38)
                .cuboid(-6.0F, -9.0F, -10.0F, 12.0F, 1.0F, 5.0F, new Dilation(0.0F))
                .uv(98, 19)
                .cuboid(-5.0F, -8.0F, -2.0F, 1.0F, 5.0F, 6.0F, new Dilation(0.0F))
                .uv(113, 19)
                .cuboid(4.0F, -8.0F, -2.0F, 1.0F, 5.0F, 6.0F, new Dilation(0.0F))
                .uv(89, 51)
                .cuboid(-4.0F, -7.0F, -5.0F, 3.0F, 2.0F, 1.0F, new Dilation(0.0F))
                .uv(98, 51)
                .cuboid(1.0F, -7.0F, -5.0F, 3.0F, 2.0F, 1.0F, new Dilation(0.0F))
                .uv(114, 51)
                .cuboid(-1.0F, -7.0F, -5.0F, 2.0F, 1.0F, 1.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, 6.0F, 0.0F));

    ModelPartData quill =
        head.addChild(
            "quill",
            ModelPartBuilder.create()
                .uv(64, 51)
                .cuboid(0.0F, -3.0F, -1.0F, 1.0F, 6.0F, 1.0F, new Dilation(0.0F)),
            ModelTransform.pivot(5.0F, -9.0F, 1.0F));

    ModelPartData quill_vane_r1 =
        quill.addChild(
            "quill_vane_r1",
            ModelPartBuilder.create()
                .uv(0, 38)
                .cuboid(0.0F, -9.0F, -2.0F, 1.0F, 9.0F, 3.0F, new Dilation(0.0F)),
            ModelTransform.of(0.0F, -2.0F, -1.0F, 0.2443F, 0.0F, 0.0F));

    ModelPartData body =
        modelPartData.addChild(
            "body",
            ModelPartBuilder.create()
                .uv(0, 19)
                .cuboid(-5.0F, 0.0F, -4.0F, 10.0F, 10.0F, 8.0F, new Dilation(0.0F))
                .uv(51, 38)
                .cuboid(-5.0F, 0.0F, 4.0F, 10.0F, 10.0F, 1.0F, new Dilation(0.0F))
                .uv(41, 0)
                .cuboid(-6.0F, 9.0F, -5.0F, 12.0F, 3.0F, 10.0F, new Dilation(0.0F))
                .uv(78, 51)
                .cuboid(-8.0F, 8.0F, -1.0F, 2.0F, 3.0F, 3.0F, new Dilation(0.0F))
                .uv(109, 38)
                .cuboid(6.0F, 8.0F, -2.0F, 1.0F, 5.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, 6.0F, 0.0F));

    ModelPartData ledger =
        body.addChild(
            "ledger",
            ModelPartBuilder.create()
                .uv(67, 19)
                .cuboid(-6.0F, -4.0F, -3.0F, 12.0F, 10.0F, 3.0F, new Dilation(0.0F))
                .uv(107, 51)
                .cuboid(-1.0F, 0.0F, -4.0F, 2.0F, 2.0F, 1.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, 6.0F, -5.0F));

    ModelPartData right_arm =
        modelPartData.addChild(
            "right_arm",
            ModelPartBuilder.create()
                .uv(37, 19)
                .cuboid(-2.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, new Dilation(0.0F))
                .uv(34, 51)
                .cuboid(-2.0F, 10.0F, -2.0F, 3.0F, 2.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-6.0F, 8.0F, 0.0F));

    ModelPartData left_arm =
        modelPartData.addChild(
            "left_arm",
            ModelPartBuilder.create()
                .uv(52, 19)
                .cuboid(-1.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, new Dilation(0.0F))
                .uv(49, 51)
                .cuboid(-1.0F, 10.0F, -2.0F, 3.0F, 2.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.pivot(6.0F, 8.0F, 0.0F));

    ModelPartData right_leg =
        modelPartData.addChild(
            "right_leg",
            ModelPartBuilder.create()
                .uv(0, 51)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, new Dilation(0.0F))
                .uv(9, 38)
                .cuboid(-2.0F, 5.0F, -4.0F, 4.0F, 3.0F, 6.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-2.0F, 16.0F, 0.0F));

    ModelPartData left_leg =
        modelPartData.addChild(
            "left_leg",
            ModelPartBuilder.create()
                .uv(17, 51)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F, new Dilation(0.0F))
                .uv(30, 38)
                .cuboid(-2.0F, 5.0F, -4.0F, 4.0F, 3.0F, 6.0F, new Dilation(0.0F)),
            ModelTransform.pivot(2.0F, 16.0F, 0.0F));
    return TexturedModelData.of(modelData, 128, 128);
  }

  @Override
  protected void pose(
      final ClerkEntity entity, final float limbAngle, final float limbDistance, final float age) {
    leftArm.pitch = GaitCurves.CLUTCH;
    rightArm.pitch = GaitCurves.CLUTCH;
    leftArm.yaw = GaitCurves.CLUTCH_IN;
    rightArm.yaw = -GaitCurves.CLUTCH_IN;
    quill.roll += GaitCurves.jingle(limbAngle, limbDistance, age) / 2.0f;
    if (entity.isHiding()) {
      body.pitch += GaitCurves.COWER;
      head.pitch += GaitCurves.COWER;
      head.pivotZ -= GaitCurves.COWER_FORWARD;
      leftArm.pivotZ -= GaitCurves.COWER_FORWARD;
      rightArm.pivotZ -= GaitCurves.COWER_FORWARD;
    }
  }
}
