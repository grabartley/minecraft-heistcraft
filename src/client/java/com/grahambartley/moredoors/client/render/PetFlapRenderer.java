package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.MoreDoors;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public final class PetFlapRenderer {

  public static final Identifier FLAP = Identifier.of(MoreDoors.MOD_ID, "block/mechanism/pet_flap");

  private static final float CENTRE = 0.5f;
  private static final float PIXEL = 1.0f / 16.0f;
  private static final float PIVOT_X = 1.5f * PIXEL;
  private static final float PIVOT_Y = 7.0f * PIXEL;
  private static final float PIVOT_Z = 8.0f * PIXEL;
  private static final float MODEL_TURN_PER_FACING = 90.0f;

  private PetFlapRenderer() {}

  public static void render(
      final BlockState cell,
      final double degrees,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    matrices.push();
    matrices.translate(CENTRE, CENTRE, CENTRE);
    matrices.multiply(
        RotationAxis.POSITIVE_Y.rotationDegrees(
            -((cell.get(DoorBlock.FACING).getHorizontal() + 1) % 4) * MODEL_TURN_PER_FACING));
    matrices.translate(PIVOT_X - CENTRE, PIVOT_Y - CENTRE, PIVOT_Z - CENTRE);
    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) degrees));
    matrices.translate(-PIVOT_X, -PIVOT_Y, -PIVOT_Z);
    MinecraftClient.getInstance()
        .getBlockRenderManager()
        .getModelRenderer()
        .render(
            matrices.peek(),
            consumers.getBuffer(TexturedRenderLayers.getEntityCutout()),
            null,
            MinecraftClient.getInstance().getBakedModelManager().getModel(FLAP),
            1.0f,
            1.0f,
            1.0f,
            light,
            OverlayTexture.DEFAULT_UV);
    matrices.pop();
  }
}
