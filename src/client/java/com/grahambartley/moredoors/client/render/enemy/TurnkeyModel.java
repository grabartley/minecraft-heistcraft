package com.grahambartley.moredoors.client.render.enemy;

import com.grahambartley.moredoors.vault.enemy.TurnkeyEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

public final class TurnkeyModel extends CountingOrderModel<TurnkeyEntity> {

  private final ModelPart keys;

  public TurnkeyModel(final ModelPart root) {
    super(root);
    keys = body.getChild("keys");
  }

  public static TexturedModelData getTexturedModelData() {
    ModelData modelData = new ModelData();
    ModelPartData modelPartData = modelData.getRoot();
    ModelPartData head =
        modelPartData.addChild(
            "head",
            ModelPartBuilder.create()
                .uv(0, 18)
                .cuboid(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new Dilation(0.0F))
                .uv(34, 67)
                .cuboid(-1.0F, -5.0F, -6.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F))
                .uv(84, 0)
                .cuboid(-5.0F, -10.0F, -5.0F, 10.0F, 2.0F, 10.0F, new Dilation(0.0F))
                .uv(35, 0)
                .cuboid(-6.0F, -13.0F, -6.0F, 12.0F, 3.0F, 12.0F, new Dilation(0.0F))
                .uv(43, 67)
                .cuboid(-5.0F, -9.0F, -8.0F, 10.0F, 1.0F, 3.0F, new Dilation(0.0F))
                .uv(9, 75)
                .cuboid(-1.0F, -12.0F, -7.0F, 2.0F, 2.0F, 1.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, 0.0F, 0.0F));

    ModelPartData body =
        modelPartData.addChild(
            "body",
            ModelPartBuilder.create()
                .uv(33, 18)
                .cuboid(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F, new Dilation(0.0F))
                .uv(62, 18)
                .cuboid(-5.0F, 12.0F, -4.0F, 10.0F, 8.0F, 8.0F, new Dilation(0.0F))
                .uv(0, 37)
                .cuboid(-5.0F, 11.0F, -4.0F, 10.0F, 2.0F, 8.0F, new Dilation(0.1F))
                .uv(16, 75)
                .cuboid(-1.0F, 11.0F, -5.0F, 2.0F, 2.0F, 1.0F, new Dilation(0.0F))
                .uv(95, 67)
                .cuboid(5.0F, 11.0F, -1.0F, 1.0F, 2.0F, 2.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, 0.0F, 0.0F));

    ModelPartData keys =
        body.addChild(
            "keys",
            ModelPartBuilder.create()
                .uv(71, 37)
                .cuboid(0.0F, 0.0F, -3.0F, 2.0F, 1.0F, 6.0F, new Dilation(0.0F))
                .uv(88, 37)
                .cuboid(0.0F, 6.0F, -3.0F, 2.0F, 1.0F, 6.0F, new Dilation(0.0F))
                .uv(70, 67)
                .cuboid(0.0F, 1.0F, -3.0F, 2.0F, 5.0F, 1.0F, new Dilation(0.0F))
                .uv(77, 67)
                .cuboid(0.0F, 1.0F, 2.0F, 2.0F, 5.0F, 1.0F, new Dilation(0.0F))
                .uv(102, 67)
                .cuboid(0.0F, 7.0F, -2.0F, 2.0F, 3.0F, 1.0F, new Dilation(0.0F))
                .uv(109, 67)
                .cuboid(0.0F, 8.0F, -4.0F, 2.0F, 2.0F, 2.0F, new Dilation(0.0F))
                .uv(118, 67)
                .cuboid(0.0F, 7.0F, 1.0F, 2.0F, 3.0F, 1.0F, new Dilation(0.0F))
                .uv(0, 75)
                .cuboid(0.0F, 8.0F, 2.0F, 2.0F, 2.0F, 2.0F, new Dilation(0.0F)),
            ModelTransform.pivot(6.0F, 13.0F, 0.0F));

    ModelPartData right_arm =
        modelPartData.addChild(
            "right_arm",
            ModelPartBuilder.create()
                .uv(37, 37)
                .cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new Dilation(0.0F))
                .uv(0, 67)
                .cuboid(-3.0F, 10.0F, -2.0F, 4.0F, 3.0F, 4.0F, new Dilation(0.0F))
                .uv(105, 37)
                .cuboid(-4.0F, -4.0F, -3.0F, 5.0F, 3.0F, 6.0F, new Dilation(0.0F))
                .uv(0, 0)
                .cuboid(-2.0F, 11.0F, -12.0F, 2.0F, 2.0F, 15.0F, new Dilation(0.0F))
                .uv(84, 67)
                .cuboid(-3.0F, 10.0F, -3.0F, 4.0F, 4.0F, 1.0F, new Dilation(0.0F))
                .uv(57, 54)
                .cuboid(-3.0F, 10.0F, -17.0F, 4.0F, 4.0F, 5.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-5.0F, 2.0F, 0.0F));

    ModelPartData left_arm =
        modelPartData.addChild(
            "left_arm",
            ModelPartBuilder.create()
                .uv(54, 37)
                .cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new Dilation(0.0F))
                .uv(17, 67)
                .cuboid(-1.0F, 10.0F, -2.0F, 4.0F, 3.0F, 4.0F, new Dilation(0.0F))
                .uv(0, 54)
                .cuboid(-1.0F, -4.0F, -3.0F, 5.0F, 3.0F, 6.0F, new Dilation(0.0F)),
            ModelTransform.pivot(5.0F, 2.0F, 0.0F));

    ModelPartData right_leg =
        modelPartData.addChild(
            "right_leg",
            ModelPartBuilder.create()
                .uv(23, 54)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new Dilation(0.0F))
                .uv(76, 54)
                .cuboid(-2.0F, 7.0F, -3.0F, 4.0F, 5.0F, 5.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-2.0F, 12.0F, 0.0F));

    ModelPartData left_leg =
        modelPartData.addChild(
            "left_leg",
            ModelPartBuilder.create()
                .uv(40, 54)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new Dilation(0.0F))
                .uv(95, 54)
                .cuboid(-2.0F, 7.0F, -3.0F, 4.0F, 5.0F, 5.0F, new Dilation(0.0F)),
            ModelTransform.pivot(2.0F, 12.0F, 0.0F));
    return TexturedModelData.of(modelData, 128, 128);
  }

  @Override
  protected void pose(
      final TurnkeyEntity entity,
      final float limbAngle,
      final float limbDistance,
      final float age) {
    keys.pitch += GaitCurves.jingle(limbAngle, limbDistance, age);
    rightArm.pitch += GaitCurves.overhead(handSwingProgress);
  }
}
