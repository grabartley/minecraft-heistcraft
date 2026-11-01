package com.grahambartley.moredoors.client.render.enemy;

import com.grahambartley.moredoors.vault.enemy.AuditorEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

public final class AuditorModel extends CountingOrderModel<AuditorEntity> {

  private final ModelPart coins;
  private final ModelPart scales;
  private final ModelPart ledger;

  public AuditorModel(final ModelPart root) {
    super(root);
    coins = body.getChild("coins");
    scales = rightArm.getChild("scales");
    ledger = leftArm.getChild("ledger");
  }

  public static TexturedModelData getTexturedModelData() {
    ModelData modelData = new ModelData();
    ModelPartData modelPartData = modelData.getRoot();
    ModelPartData head =
        modelPartData.addChild(
            "head",
            ModelPartBuilder.create()
                .uv(0, 120)
                .cuboid(-5.0F, -12.0F, -5.0F, 10.0F, 12.0F, 10.0F, new Dilation(0.0F))
                .uv(106, 143)
                .cuboid(-1.0F, -7.0F, -8.0F, 2.0F, 6.0F, 3.0F, new Dilation(0.0F))
                .uv(61, 157)
                .cuboid(-5.0F, -7.0F, -6.0F, 10.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(134, 143)
                .cuboid(-3.0F, -1.0F, -6.0F, 6.0F, 5.0F, 2.0F, new Dilation(0.0F))
                .uv(102, 93)
                .cuboid(-6.0F, -14.0F, -6.0F, 12.0F, 3.0F, 12.0F, new Dilation(0.0F))
                .uv(41, 120)
                .cuboid(-5.0F, -19.0F, -5.0F, 10.0F, 5.0F, 10.0F, new Dilation(0.0F))
                .uv(76, 143)
                .cuboid(-3.0F, -23.0F, -3.0F, 6.0F, 4.0F, 6.0F, new Dilation(0.0F))
                .uv(183, 143)
                .cuboid(-1.0F, -26.0F, -1.0F, 2.0F, 3.0F, 2.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, -4.0F, 0.0F));

    ModelPartData body =
        modelPartData.addChild(
            "body",
            ModelPartBuilder.create()
                .uv(41, 93)
                .cuboid(-9.0F, 0.0F, -6.0F, 18.0F, 14.0F, 12.0F, new Dilation(0.0F))
                .uv(89, 51)
                .cuboid(-11.0F, -2.0F, -8.0F, 22.0F, 4.0F, 16.0F, new Dilation(0.0F))
                .uv(148, 120)
                .cuboid(-11.0F, -16.0F, 6.0F, 22.0F, 14.0F, 2.0F, new Dilation(0.0F))
                .uv(151, 143)
                .cuboid(-3.0F, -16.0F, 5.0F, 6.0F, 6.0F, 1.0F, new Dilation(0.0F))
                .uv(106, 0)
                .cuboid(-11.0F, 14.0F, -9.0F, 22.0F, 7.0F, 18.0F, new Dilation(0.0F))
                .uv(9, 0)
                .cuboid(-13.0F, 21.0F, -11.0F, 26.0F, 6.0F, 22.0F, new Dilation(0.0F))
                .uv(57, 72)
                .cuboid(-10.0F, 13.0F, -7.0F, 20.0F, 2.0F, 14.0F, new Dilation(0.2F)),
            ModelTransform.pivot(0.0F, -4.0F, 0.0F));

    ModelPartData coins =
        body.addChild(
            "coins",
            ModelPartBuilder.create()
                .uv(192, 143)
                .cuboid(-16.0F, -2.0F, -14.0F, 3.0F, 4.0F, 1.0F, new Dilation(0.0F))
                .uv(201, 143)
                .cuboid(14.0F, -4.0F, -14.0F, 3.0F, 4.0F, 1.0F, new Dilation(0.0F))
                .uv(210, 143)
                .cuboid(-16.0F, -2.0F, 12.0F, 3.0F, 4.0F, 1.0F, new Dilation(0.0F))
                .uv(219, 143)
                .cuboid(14.0F, -4.0F, 12.0F, 3.0F, 4.0F, 1.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, 12.0F, 0.0F));

    ModelPartData right_arm =
        modelPartData.addChild(
            "right_arm",
            ModelPartBuilder.create()
                .uv(151, 93)
                .cuboid(-5.0F, -6.0F, -6.0F, 7.0F, 7.0F, 12.0F, new Dilation(0.0F))
                .uv(82, 120)
                .cuboid(-4.0F, 1.0F, -5.0F, 6.0F, 10.0F, 10.0F, new Dilation(0.0F))
                .uv(126, 72)
                .cuboid(-5.0F, 11.0F, -7.0F, 8.0F, 6.0F, 14.0F, new Dilation(0.0F))
                .uv(197, 120)
                .cuboid(-3.0F, 17.0F, -4.0F, 4.0F, 4.0F, 8.0F, new Dilation(0.0F))
                .uv(228, 143)
                .cuboid(-6.0F, 18.0F, -1.0F, 3.0F, 2.0F, 2.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-11.0F, -1.0F, 0.0F));

    ModelPartData scales =
        right_arm.addChild(
            "scales",
            ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(-7.0F, -40.0F, 1.0F, 2.0F, 46.0F, 2.0F, new Dilation(0.0F))
                .uv(117, 143)
                .cuboid(-8.0F, -44.0F, 0.0F, 4.0F, 4.0F, 4.0F, new Dilation(0.0F))
                .uv(0, 157)
                .cuboid(-18.0F, -39.0F, 1.0F, 24.0F, 2.0F, 2.0F, new Dilation(0.0F))
                .uv(66, 143)
                .cuboid(-18.0F, -37.0F, 2.0F, 1.0F, 12.0F, 1.0F, new Dilation(0.0F))
                .uv(0, 143)
                .cuboid(-22.0F, -25.0F, -2.0F, 9.0F, 2.0F, 7.0F, new Dilation(0.0F))
                .uv(71, 143)
                .cuboid(4.0F, -37.0F, 2.0F, 1.0F, 12.0F, 1.0F, new Dilation(0.0F))
                .uv(33, 143)
                .cuboid(0.0F, -25.0F, -2.0F, 9.0F, 2.0F, 7.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-1.0F, 19.0F, -2.0F));

    ModelPartData left_arm =
        modelPartData.addChild(
            "left_arm",
            ModelPartBuilder.create()
                .uv(190, 93)
                .cuboid(-2.0F, -6.0F, -6.0F, 7.0F, 7.0F, 12.0F, new Dilation(0.0F))
                .uv(115, 120)
                .cuboid(-2.0F, 1.0F, -5.0F, 6.0F, 10.0F, 10.0F, new Dilation(0.0F))
                .uv(171, 72)
                .cuboid(-3.0F, 11.0F, -7.0F, 8.0F, 6.0F, 14.0F, new Dilation(0.0F))
                .uv(222, 120)
                .cuboid(-1.0F, 17.0F, -4.0F, 4.0F, 4.0F, 8.0F, new Dilation(0.0F)),
            ModelTransform.pivot(11.0F, -1.0F, 0.0F));

    ModelPartData ledger =
        left_arm.addChild(
            "ledger",
            ModelPartBuilder.create()
                .uv(0, 51)
                .cuboid(-17.0F, -8.0F, -15.0F, 26.0F, 2.0F, 18.0F, new Dilation(0.0F))
                .uv(101, 143)
                .cuboid(8.0F, -6.0F, -7.0F, 1.0F, 5.0F, 1.0F, new Dilation(0.0F))
                .uv(166, 143)
                .cuboid(6.0F, -1.0F, -8.0F, 5.0F, 4.0F, 3.0F, new Dilation(0.0F)),
            ModelTransform.pivot(1.0F, 19.0F, -8.0F));

    ModelPartData page_b_r1 =
        ledger.addChild(
            "page_b_r1",
            ModelPartBuilder.create()
                .uv(0, 72)
                .cuboid(-12.0F, 0.0F, -8.0F, 12.0F, 1.0F, 16.0F, new Dilation(0.0F)),
            ModelTransform.of(-4.0F, -9.0F, -6.0F, 0.0F, 0.0F, 0.2443F));

    ModelPartData page_a_r1 =
        ledger.addChild(
            "page_a_r1",
            ModelPartBuilder.create()
                .uv(166, 51)
                .cuboid(0.0F, 0.0F, -8.0F, 12.0F, 1.0F, 16.0F, new Dilation(0.0F)),
            ModelTransform.of(-4.0F, -9.0F, -6.0F, 0.0F, 0.0F, -0.2443F));

    ModelPartData right_leg =
        modelPartData.addChild(
            "right_leg",
            ModelPartBuilder.create()
                .uv(216, 72)
                .cuboid(-3.0F, 5.0F, -14.0F, 6.0F, 3.0F, 14.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-4.0F, 16.0F, 0.0F));

    ModelPartData left_leg =
        modelPartData.addChild(
            "left_leg",
            ModelPartBuilder.create()
                .uv(0, 93)
                .cuboid(-3.0F, 5.0F, -14.0F, 6.0F, 3.0F, 14.0F, new Dilation(0.0F)),
            ModelTransform.pivot(4.0F, 16.0F, 0.0F));
    return TexturedModelData.of(modelData, 256, 256);
  }

  @Override
  protected void pose(
      final AuditorEntity entity,
      final float limbAngle,
      final float limbDistance,
      final float age) {
    leftArm.pitch = 0.0f;
    rightArm.pitch = 0.0f;
    coins.yaw = age * GaitCurves.COIN_SPIN;
    coins.pivotY += GaitCurves.bob(age);
    scales.roll += GaitCurves.jingle(limbAngle, limbDistance, age) / 3.0f;
    ledger.pivotY += GaitCurves.bob(age) / 2.0f;
    rightArm.pitch += GaitCurves.overhead(handSwingProgress);
  }
}
