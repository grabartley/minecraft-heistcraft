package com.grahambartley.moredoors.client.render.enemy;

import com.grahambartley.moredoors.vault.enemy.BellringerEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

public final class BellringerModel extends CountingOrderModel<BellringerEntity> {

  private final ModelPart hoodTip;
  private final ModelPart backBell;

  public BellringerModel(final ModelPart root) {
    super(root);
    hoodTip = head.getChild("hood_tip");
    backBell = body.getChild("back_bell");
  }

  public static TexturedModelData getTexturedModelData() {
    ModelData modelData = new ModelData();
    ModelPartData modelPartData = modelData.getRoot();
    ModelPartData head =
        modelPartData.addChild(
            "head",
            ModelPartBuilder.create()
                .uv(0, 20)
                .cuboid(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new Dilation(0.0F))
                .uv(79, 65)
                .cuboid(-1.0F, -5.0F, -6.0F, 2.0F, 4.0F, 2.0F, new Dilation(0.0F))
                .uv(0, 0)
                .cuboid(-5.0F, -12.0F, -5.0F, 10.0F, 3.0F, 10.0F, new Dilation(0.0F))
                .uv(33, 20)
                .cuboid(-5.0F, -9.0F, -3.0F, 1.0F, 9.0F, 8.0F, new Dilation(0.0F))
                .uv(52, 20)
                .cuboid(4.0F, -9.0F, -3.0F, 1.0F, 9.0F, 8.0F, new Dilation(0.0F))
                .uv(25, 54)
                .cuboid(-4.0F, -9.0F, 4.0F, 8.0F, 9.0F, 1.0F, new Dilation(0.0F))
                .uv(25, 73)
                .cuboid(-5.0F, -9.0F, -6.0F, 10.0F, 1.0F, 1.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, 0.0F, 0.0F));

    ModelPartData hood_tip =
        head.addChild(
            "hood_tip",
            ModelPartBuilder.create()
                .uv(93, 54)
                .cuboid(-3.0F, -2.0F, 0.0F, 6.0F, 4.0F, 4.0F, new Dilation(0.0F))
                .uv(0, 65)
                .cuboid(-2.0F, -1.0F, 4.0F, 4.0F, 3.0F, 4.0F, new Dilation(0.0F))
                .uv(17, 65)
                .cuboid(-1.0F, 1.0F, 8.0F, 2.0F, 2.0F, 4.0F, new Dilation(0.0F))
                .uv(110, 65)
                .cuboid(-1.0F, 3.0F, 11.0F, 2.0F, 2.0F, 2.0F, new Dilation(0.0F))
                .uv(30, 65)
                .cuboid(-2.0F, 5.0F, 10.0F, 4.0F, 3.0F, 4.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, -10.0F, 5.0F));

    ModelPartData body =
        modelPartData.addChild(
            "body",
            ModelPartBuilder.create()
                .uv(33, 39)
                .cuboid(-3.0F, 0.0F, -2.0F, 6.0F, 10.0F, 4.0F, new Dilation(0.0F))
                .uv(78, 54)
                .cuboid(-3.0F, 10.0F, -3.0F, 6.0F, 8.0F, 1.0F, new Dilation(0.0F))
                .uv(64, 65)
                .cuboid(-3.0F, 10.0F, 2.0F, 6.0F, 6.0F, 1.0F, new Dilation(0.0F))
                .uv(85, 39)
                .cuboid(-4.0F, 9.0F, -3.0F, 8.0F, 2.0F, 6.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, 0.0F, 0.0F));

    ModelPartData shoulder_rope_r1 =
        body.addChild(
            "shoulder_rope_r1",
            ModelPartBuilder.create()
                .uv(82, 0)
                .cuboid(-3.0F, -5.0F, -3.0F, 2.0F, 13.0F, 6.0F, new Dilation(0.0F)),
            ModelTransform.of(0.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.4887F));

    ModelPartData back_bell =
        body.addChild(
            "back_bell",
            ModelPartBuilder.create()
                .uv(0, 73)
                .cuboid(-5.0F, -2.0F, 0.0F, 10.0F, 2.0F, 2.0F, new Dilation(0.0F))
                .uv(47, 65)
                .cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 2.0F, 4.0F, new Dilation(0.0F))
                .uv(0, 54)
                .cuboid(-3.0F, 2.0F, -1.0F, 6.0F, 4.0F, 6.0F, new Dilation(0.0F))
                .uv(0, 39)
                .cuboid(-4.0F, 6.0F, -2.0F, 8.0F, 4.0F, 8.0F, new Dilation(0.0F))
                .uv(41, 0)
                .cuboid(-5.0F, 10.0F, -3.0F, 10.0F, 2.0F, 10.0F, new Dilation(0.0F))
                .uv(101, 65)
                .cuboid(-1.0F, 12.0F, 1.0F, 2.0F, 3.0F, 2.0F, new Dilation(0.0F)),
            ModelTransform.pivot(0.0F, -1.0F, 3.0F));

    ModelPartData right_arm =
        modelPartData.addChild(
            "right_arm",
            ModelPartBuilder.create()
                .uv(71, 20)
                .cuboid(-3.0F, -2.0F, -1.0F, 3.0F, 14.0F, 3.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-4.0F, 2.0F, 0.0F));

    ModelPartData left_arm =
        modelPartData.addChild(
            "left_arm",
            ModelPartBuilder.create()
                .uv(84, 20)
                .cuboid(0.0F, -2.0F, -1.0F, 3.0F, 14.0F, 3.0F, new Dilation(0.0F))
                .uv(54, 39)
                .cuboid(1.0F, 12.0F, 0.0F, 1.0F, 9.0F, 1.0F, new Dilation(0.0F))
                .uv(88, 65)
                .cuboid(0.0F, 21.0F, -1.0F, 3.0F, 2.0F, 3.0F, new Dilation(0.0F)),
            ModelTransform.pivot(4.0F, 2.0F, 0.0F));

    ModelPartData right_leg =
        modelPartData.addChild(
            "right_leg",
            ModelPartBuilder.create()
                .uv(59, 39)
                .cuboid(-2.0F, 0.0F, -2.0F, 3.0F, 11.0F, 3.0F, new Dilation(0.0F))
                .uv(44, 54)
                .cuboid(-2.0F, 11.0F, -4.0F, 3.0F, 3.0F, 5.0F, new Dilation(0.0F)),
            ModelTransform.pivot(-2.0F, 10.0F, 0.0F));

    ModelPartData left_leg =
        modelPartData.addChild(
            "left_leg",
            ModelPartBuilder.create()
                .uv(72, 39)
                .cuboid(-1.0F, 0.0F, -2.0F, 3.0F, 11.0F, 3.0F, new Dilation(0.0F))
                .uv(61, 54)
                .cuboid(-1.0F, 11.0F, -4.0F, 3.0F, 3.0F, 5.0F, new Dilation(0.0F)),
            ModelTransform.pivot(2.0F, 10.0F, 0.0F));
    return TexturedModelData.of(modelData, 128, 128);
  }

  @Override
  protected void pose(
      final BellringerEntity entity,
      final float limbAngle,
      final float limbDistance,
      final float age) {
    hoodTip.pitch += GaitCurves.jingle(limbAngle, limbDistance, age);
    backBell.pitch += GaitCurves.jingle(limbAngle, limbDistance, age) / 2.0f;
    if (entity.isRunning()) {
      final float lean = GaitCurves.SPRINT_LEAN;
      body.pitch += lean;
      head.pitch -= lean / 2.0f;
      leftArm.pitch += GaitCurves.pump(limbAngle);
      rightArm.pitch -= GaitCurves.pump(limbAngle);
    }
  }
}
