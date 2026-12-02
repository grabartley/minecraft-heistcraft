package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gate.GateLeverBlock;
import com.grahambartley.heistcraft.gate.GateLeverBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public final class GateLeverRenderer implements BlockEntityRenderer<GateLeverBlockEntity> {

  public static final Identifier HANDLE =
      Identifier.of(HeistCraft.MOD_ID, "block/mechanism/gate_lever_handle");

  private static final float CENTRE = 0.5f;
  private static final float PIVOT_Y = 4.25f / 16.0f;

  public GateLeverRenderer(final BlockEntityRendererFactory.Context context) {}

  @Override
  public void render(
      final GateLeverBlockEntity entity,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light,
      final int overlay) {
    final BlockState state = entity.getCachedState();
    if (entity.getWorld() == null || !(state.getBlock() instanceof GateLeverBlock)) {
      return;
    }
    final double sinceSwing = entity.getWorld().getTime() + tickDelta - entity.swungAt();
    final BakedModel handle = MinecraftClient.getInstance().getBakedModelManager().getModel(HANDLE);
    matrices.push();
    matrices.translate(CENTRE, CENTRE, CENTRE);
    matrices.multiply(
        RotationAxis.POSITIVE_Y.rotationDegrees(
            -GateLeverPose.yDegrees(
                state.get(GateLeverBlock.FACE), state.get(GateLeverBlock.FACING))));
    matrices.multiply(
        RotationAxis.POSITIVE_X.rotationDegrees(
            -GateLeverPose.xDegrees(state.get(GateLeverBlock.FACE))));
    matrices.translate(0.0f, PIVOT_Y - CENTRE, 0.0f);
    matrices.multiply(
        RotationAxis.POSITIVE_X.rotationDegrees(
            GateLeverSwing.tiltDegrees(state.get(GateLeverBlock.RAISED), sinceSwing)));
    matrices.translate(-CENTRE, -PIVOT_Y, -CENTRE);
    MinecraftClient.getInstance()
        .getBlockRenderManager()
        .getModelRenderer()
        .render(
            matrices.peek(),
            consumers.getBuffer(TexturedRenderLayers.getEntityCutout()),
            null,
            handle,
            1.0f,
            1.0f,
            1.0f,
            light,
            OverlayTexture.DEFAULT_UV);
    matrices.pop();
  }
}
