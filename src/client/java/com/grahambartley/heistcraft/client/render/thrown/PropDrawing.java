package com.grahambartley.heistcraft.client.render.thrown;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;

public final class PropDrawing {

  private static final Map<BakedModel, PropShape> SHAPES = new WeakHashMap<>();

  private PropDrawing() {}

  public static PropShape shapeOf(final BakedModel model) {
    return SHAPES.computeIfAbsent(model, PropShape::of);
  }

  public static void drawCentred(
      final ItemRenderer items,
      final ItemStack stack,
      final BakedModel model,
      final PropShape shape,
      final float scale,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    matrices.scale(scale, scale, scale);
    matrices.translate(
        0.5f - shape.centre().x(), 0.5f - shape.centre().y(), 0.5f - shape.centre().z());
    items.renderItem(
        stack,
        ModelTransformationMode.NONE,
        false,
        matrices,
        consumers,
        light,
        OverlayTexture.DEFAULT_UV,
        model);
  }
}
