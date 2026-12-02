package com.grahambartley.heistcraft.client.lock;

import com.grahambartley.heistcraft.lock.DoorLock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

final class FittedLockDrawing {

  private FittedLockDrawing() {}

  static void draw(
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final DoorLock lock,
      final int light) {
    matrices.translate(-0.5, -0.5, -0.5);
    final MinecraftClient client = MinecraftClient.getInstance();
    client
        .getBlockRenderManager()
        .getModelRenderer()
        .render(
            matrices.peek(),
            consumers.getBuffer(TexturedRenderLayers.getEntityCutout()),
            null,
            client
                .getBakedModelManager()
                .getModel(FittedLockModels.of(lock.metal(), lock.locked(), lock.alarmed())),
            1.0f,
            1.0f,
            1.0f,
            light,
            OverlayTexture.DEFAULT_UV);
  }
}
