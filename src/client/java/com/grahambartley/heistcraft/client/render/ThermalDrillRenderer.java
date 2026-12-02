package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.kit.ThermalDrillBlock;
import com.grahambartley.heistcraft.vault.kit.ThermalDrillBlockEntity;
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
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

public final class ThermalDrillRenderer implements BlockEntityRenderer<ThermalDrillBlockEntity> {

  public static final Identifier BIT =
      Identifier.of(HeistCraft.MOD_ID, "block/mechanism/thermal_drill_bit");

  private static final float CENTRE = 0.5f;
  private static final float BIT_REACH = 5.0f / 16.0f;

  public ThermalDrillRenderer(final BlockEntityRendererFactory.Context context) {}

  @Override
  public void render(
      final ThermalDrillBlockEntity entity,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light,
      final int overlay) {
    final BlockState state = entity.getCachedState();
    if (entity.getWorld() == null || !(state.getBlock() instanceof ThermalDrillBlock)) {
      return;
    }
    final Direction towardsTheDoor = state.get(ThermalDrillBlock.FACING);
    final boolean running = state.get(ThermalDrillBlock.RUNNING);
    final BakedModel bit = MinecraftClient.getInstance().getBakedModelManager().getModel(BIT);
    matrices.push();
    matrices.translate(CENTRE, CENTRE, CENTRE);
    matrices.multiply(
        RotationAxis.POSITIVE_Y.rotationDegrees(-towardsTheDoor.getOpposite().asRotation()));
    matrices.translate(0.0f, 0.0f, -BIT_REACH);
    matrices.multiply(
        RotationAxis.POSITIVE_Z.rotationDegrees(
            DrillBitSpin.degreesAt(running, entity.getWorld().getTime() + (double) tickDelta)));
    matrices.translate(-CENTRE, -CENTRE, -CENTRE);
    MinecraftClient.getInstance()
        .getBlockRenderManager()
        .getModelRenderer()
        .render(
            matrices.peek(),
            consumers.getBuffer(TexturedRenderLayers.getEntityCutout()),
            null,
            bit,
            1.0f,
            1.0f,
            1.0f,
            light,
            OverlayTexture.DEFAULT_UV);
    matrices.pop();
  }
}
