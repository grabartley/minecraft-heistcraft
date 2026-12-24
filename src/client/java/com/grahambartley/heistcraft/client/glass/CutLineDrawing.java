package com.grahambartley.heistcraft.client.glass;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.network.GlassCutPayload;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

final class CutLineDrawing {

  static final Identifier TEXTURE =
      Identifier.of(HeistCraft.MOD_ID, "textures/entity/glass_cut_line.png");
  private static final double HALF_WIDTH = 0.75 / 16.0;
  private static final double LIFT = 0.004;

  private CutLineDrawing() {}

  static void draw(
      final ClientWorld world,
      final GlassCutPayload cut,
      final float progress,
      final Vec3d camera,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers) {
    final BlockPos pos = cut.pos();
    final BlockState state = world.getBlockState(pos);
    CutLine.on(state.getOutlineShape(world, pos), cut.side(), cut.depth())
        .ifPresent(
            line -> {
              final int light = WorldRenderer.getLightmapCoordinates(world, pos.offset(cut.side()));
              matrices.push();
              matrices.translate(
                  pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
              final VertexConsumer buffer =
                  consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
              for (final CutLine.Piece piece : line.pieces(CutLine.stepsAt(progress))) {
                strip(buffer, matrices.peek(), line, piece, light);
              }
              matrices.pop();
            });
  }

  private static void strip(
      final VertexConsumer buffer,
      final MatrixStack.Entry entry,
      final CutLine line,
      final CutLine.Piece piece,
      final int light) {
    final double alongU = Math.signum(piece.toU() - piece.fromU()) * HALF_WIDTH;
    final double alongV = Math.signum(piece.toV() - piece.fromV()) * HALF_WIDTH;
    final double startU = piece.fromU() - alongU;
    final double startV = piece.fromV() - alongV;
    final double endU = piece.toU() + alongU;
    final double endV = piece.toV() + alongV;
    final float length = (float) (piece.length() + 2.0 * HALF_WIDTH);
    vertex(buffer, entry, line, startU - alongV, startV + alongU, 0.0f, 0.0f, light);
    vertex(buffer, entry, line, endU - alongV, endV + alongU, length, 0.0f, light);
    vertex(buffer, entry, line, endU + alongV, endV - alongU, length, 1.0f, light);
    vertex(buffer, entry, line, startU + alongV, startV - alongU, 0.0f, 1.0f, light);
  }

  private static void vertex(
      final VertexConsumer buffer,
      final MatrixStack.Entry entry,
      final CutLine line,
      final double u,
      final double v,
      final float textureU,
      final float textureV,
      final int light) {
    final Vec3d at = line.at(u, v, LIFT);
    buffer
        .vertex(entry, (float) at.x, (float) at.y, (float) at.z)
        .color(255, 255, 255, 255)
        .texture(textureU, textureV)
        .overlay(OverlayTexture.DEFAULT_UV)
        .light(light)
        .normal(
            entry, line.side().getOffsetX(), line.side().getOffsetY(), line.side().getOffsetZ());
  }
}
