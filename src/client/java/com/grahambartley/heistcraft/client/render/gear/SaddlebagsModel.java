package com.grahambartley.heistcraft.client.render.gear;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public final class SaddlebagsModel {

  public static final EntityModelLayer LAYER =
      new EntityModelLayer(Identifier.of(HeistCraft.MOD_ID, "saddlebags"), "main");
  public static final Identifier TEXTURE =
      Identifier.of(HeistCraft.MOD_ID, "textures/entity/saddlebags.png");
  private static final int TEXTURE_WIDTH = 64;
  private static final int TEXTURE_HEIGHT = 32;

  private SaddlebagsModel() {}

  public static TexturedModelData getTexturedModelData() {
    final ModelData data = new ModelData();
    final ModelPartData root = data.getRoot();
    root.addChild(
        "left_bag",
        ModelPartBuilder.create().uv(0, 0).cuboid(5.0f, -4.0f, -1.5f, 3.0f, 6.0f, 7.0f),
        ModelTransform.NONE);
    root.addChild(
        "right_bag",
        ModelPartBuilder.create()
            .uv(0, 13)
            .mirrored()
            .cuboid(-8.0f, -4.0f, -1.5f, 3.0f, 6.0f, 7.0f),
        ModelTransform.NONE);
    root.addChild(
        "left_flap",
        ModelPartBuilder.create().uv(20, 0).cuboid(4.5f, -4.5f, -2.0f, 4.0f, 2.0f, 8.0f),
        ModelTransform.NONE);
    root.addChild(
        "right_flap",
        ModelPartBuilder.create()
            .uv(20, 10)
            .mirrored()
            .cuboid(-8.5f, -4.5f, -2.0f, 4.0f, 2.0f, 8.0f),
        ModelTransform.NONE);
    root.addChild(
        "strap",
        ModelPartBuilder.create().uv(20, 20).cuboid(-6.0f, -8.5f, 2.5f, 12.0f, 1.0f, 2.0f),
        ModelTransform.NONE);
    root.addChild(
        "left_hanger",
        ModelPartBuilder.create().uv(44, 0).cuboid(5.0f, -8.0f, 2.5f, 1.0f, 4.0f, 2.0f),
        ModelTransform.NONE);
    root.addChild(
        "right_hanger",
        ModelPartBuilder.create().uv(50, 0).mirrored().cuboid(-6.0f, -8.0f, 2.5f, 1.0f, 4.0f, 2.0f),
        ModelTransform.NONE);
    return TexturedModelData.of(data, TEXTURE_WIDTH, TEXTURE_HEIGHT);
  }
}
