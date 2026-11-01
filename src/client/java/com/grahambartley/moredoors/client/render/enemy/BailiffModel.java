package com.grahambartley.moredoors.client.render.enemy;

import com.grahambartley.moredoors.vault.enemy.BailiffEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

public final class BailiffModel extends CountingOrderModel<BailiffEntity> {

  public BailiffModel(final ModelPart root) {
    super(root);
  }

  public static TexturedModelData getTexturedModelData() {
    ModelData modelData = new ModelData();
    ModelPartData modelPartData = modelData.getRoot();
    ModelPartData head =
        modelPartData.addChild(
            "head",
            ModelPartBuilder.create()
                .uv(188, 39)
                .cuboid(-5.0F, -11.0F, -5.0F, 10.0F, 11.0F, 10.0F, new Dilation(0.0F))
                .uv(75, 84)
                .cuboid(-2.0F, -6.0F, -9.0F, 4.0F, 5.0F, 4.0F, new Dilation(0.0F))
                .uv(115, 0)
                .cuboid(-6.0F, -7.0F, -6.0F, 12.0F, 2.0F, 12.0F, new Dilation(0.0F))
                .uv(82, 0)
                .cuboid(-1.0F, -17.0F, -7.0F, 2.0F, 6.0F, 14.0F, new Dilation(0.0F))
                .uv(220, 63)
                .cuboid(-1.0F, -15.0F, 7.0F, 2.0F, 11.0F, 2.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, -2.0F, 0.0F));

    ModelPartData body =
        modelPartData.addChild(
            "body",
            ModelPartBuilder.create()
                .uv(139, 39)
                .cuboid(-7.0F, 0.0F, -5.0F, 14.0F, 13.0F, 10.0F, new Dilation(0.0F))
                .uv(164, 0)
                .cuboid(-5.0F, -1.0F, -6.0F, 10.0F, 2.0F, 12.0F, new Dilation(0.0F))
                .uv(0, 39)
                .cuboid(-8.0F, 13.0F, -6.0F, 16.0F, 7.0F, 12.0F, new Dilation(0.0F))
                .uv(0, 84)
                .cuboid(-6.0F, 1.0F, 5.0F, 12.0F, 11.0F, 2.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, -2.0F, 0.0F));

    ModelPartData right_arm =
        modelPartData.addChild(
            "right_arm",
            ModelPartBuilder.create()
                .uv(229, 39)
                .cuboid(-4.0F, -1.0F, -3.0F, 5.0F, 14.0F, 6.0F, new Dilation(0.0F))
                .uv(57, 39)
                .cuboid(-6.0F, -7.0F, -6.0F, 8.0F, 8.0F, 12.0F, new Dilation(0.0F))
                .uv(190, 84)
                .cuboid(-4.0F, -11.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F))
                .uv(23, 63)
                .cuboid(-5.0F, 11.0F, -4.0F, 7.0F, 6.0F, 8.0F, new Dilation(0.0F))
                .uv(41, 0)
                .cuboid(-3.0F, 13.0F, -11.0F, 3.0F, 3.0F, 17.0F, new Dilation(0.0F))
                .uv(29, 84)
                .cuboid(-5.0F, 11.0F, -16.0F, 7.0F, 7.0F, 6.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-8.0F, 1.0F, 0.0F));

    ModelPartData left_arm =
        modelPartData.addChild(
            "left_arm",
            ModelPartBuilder.create()
                .uv(0, 63)
                .cuboid(-1.0F, -1.0F, -3.0F, 5.0F, 14.0F, 6.0F, new Dilation(0.0F))
                .uv(98, 39)
                .cuboid(-2.0F, -7.0F, -6.0F, 8.0F, 8.0F, 12.0F, new Dilation(0.0F))
                .uv(199, 84)
                .cuboid(2.0F, -11.0F, -1.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F))
                .uv(54, 63)
                .cuboid(-2.0F, 11.0F, -4.0F, 7.0F, 6.0F, 8.0F, new Dilation(0.0F)),
            ModelTransform.pivot(8.0F, 1.0F, 0.0F));

    ModelPartData shield =
        left_arm.addChild(
            "shield",
            ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(-14.0F, -16.0F, -1.0F, 18.0F, 30.0F, 2.0F, new Dilation(0.0F))
                .uv(56, 84)
                .cuboid(-9.0F, -6.0F, -2.0F, 8.0F, 10.0F, 1.0F, new Dilation(0.0F))
                .uv(92, 84)
                .cuboid(-15.0F, -18.0F, -2.0F, 20.0F, 2.0F, 4.0F, new Dilation(0.0F))
                .uv(141, 84)
                .cuboid(-15.0F, 13.0F, -2.0F, 20.0F, 2.0F, 4.0F, new Dilation(0.0F))
                .uv(197, 63)
                .cuboid(-2.0F, 2.0F, 1.0F, 4.0F, 6.0F, 7.0F, new Dilation(0.0F))
                .uv(208, 84)
                .cuboid(-12.0F, 8.0F, -2.0F, 2.0F, 2.0F, 1.0F, new Dilation(0.0F))
                .uv(215, 84)
                .cuboid(1.0F, 8.0F, -2.0F, 2.0F, 2.0F, 1.0F, new Dilation(0.0F))
                .uv(222, 84)
                .cuboid(-12.0F, -14.0F, -2.0F, 2.0F, 2.0F, 1.0F, new Dilation(0.0F))
                .uv(229, 84)
                .cuboid(1.0F, -14.0F, -2.0F, 2.0F, 2.0F, 1.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, 9.0F, -12.0F));

    ModelPartData right_leg =
        modelPartData.addChild(
            "right_leg",
            ModelPartBuilder.create()
                .uv(147, 63)
                .cuboid(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F, new Dilation(0.0F))
                .uv(85, 63)
                .cuboid(-4.0F, 9.0F, -5.0F, 7.0F, 3.0F, 8.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-3.0F, 12.0F, 0.0F));

    ModelPartData left_leg =
        modelPartData.addChild(
            "left_leg",
            ModelPartBuilder.create()
                .uv(172, 63)
                .cuboid(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F, new Dilation(0.0F))
                .uv(116, 63)
                .cuboid(-3.0F, 9.0F, -5.0F, 7.0F, 3.0F, 8.0F, new Dilation(0.0F)),
            ModelTransform.pivot(3.0F, 12.0F, 0.0F));
    return TexturedModelData.of(modelData, 256, 256);
  }

  @Override
  protected void pose(
      final BailiffEntity entity,
      final float limbAngle,
      final float limbDistance,
      final float age) {
    leftArm.pitch = entity.isAttacking() ? GaitCurves.BRACED : 0.0f;
    rightArm.pitch += GaitCurves.overhead(handSwingProgress);
  }
}
