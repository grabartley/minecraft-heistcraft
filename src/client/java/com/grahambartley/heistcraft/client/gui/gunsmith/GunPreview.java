package com.grahambartley.heistcraft.client.gui.gunsmith;

import com.grahambartley.heistcraft.gunsmith.menu.GunsmithLayout;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;

public final class GunPreview {

  public static final float SCALE = 34.0f;
  public static final float DEPTH = 150.0f;

  private GunPreview() {}

  public static void draw(
      final DrawContext context,
      final ItemStack gun,
      final int left,
      final int top,
      final float turn) {
    final int centreX =
        left + (GunsmithLayout.PREVIEW_TOP_LEFT.x() + GunsmithLayout.PREVIEW_BOTTOM_RIGHT.x()) / 2;
    final int centreY =
        top + (GunsmithLayout.PREVIEW_TOP_LEFT.y() + GunsmithLayout.PREVIEW_BOTTOM_RIGHT.y()) / 2;
    context.enableScissor(
        left + GunsmithLayout.PREVIEW_TOP_LEFT.x(),
        top + GunsmithLayout.PREVIEW_TOP_LEFT.y(),
        left + GunsmithLayout.PREVIEW_BOTTOM_RIGHT.x(),
        top + GunsmithLayout.PREVIEW_BOTTOM_RIGHT.y());
    final MatrixStack matrices = context.getMatrices();
    matrices.push();
    matrices.translate(centreX, centreY, DEPTH);
    matrices.scale(SCALE, -SCALE, SCALE);
    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(turn));
    DiffuseLighting.disableGuiDepthLighting();
    MinecraftClient.getInstance()
        .getItemRenderer()
        .renderItem(
            gun,
            ModelTransformationMode.FIXED,
            LightmapTextureManager.MAX_LIGHT_COORDINATE,
            OverlayTexture.DEFAULT_UV,
            matrices,
            context.getVertexConsumers(),
            MinecraftClient.getInstance().world,
            0);
    context.draw();
    DiffuseLighting.enableGuiDepthLighting();
    matrices.pop();
    context.disableScissor();
  }
}
