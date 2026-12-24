package com.grahambartley.heistcraft.client.glass;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.network.GlassCutPayload;
import java.util.List;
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
  private static final double PIXEL = 0.5 / 16.0;
  private static final double LIFT = 0.004;
  private static final double SLIT_LIFT = 0.006;

  private static final float ROWS = 3.0f;

  private enum Band {
    OUTER_RIM(0, 1.5, LIFT),
    INNER_RIM(2, 1.5, LIFT),
    SLIT(1, 0.5, SLIT_LIFT);

    private final int row;
    private final double overrun;
    private final double lift;

    Band(final int row, final double overrun, final double lift) {
      this.row = row;
      this.overrun = overrun;
      this.lift = lift;
    }

    private double from() {
      return row - ROWS / 2.0;
    }

    private double to() {
      return from() + 1.0;
    }
  }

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
              final List<CutLine.Piece> pieces = line.pieces(CutLine.stepsAt(progress));
              for (final Band band : Band.values()) {
                for (final CutLine.Piece piece : pieces) {
                  strip(buffer, matrices.peek(), line, piece, band, light);
                }
              }
              matrices.pop();
            });
  }

  private static void strip(
      final VertexConsumer buffer,
      final MatrixStack.Entry entry,
      final CutLine line,
      final CutLine.Piece piece,
      final Band band,
      final int light) {
    final double alongU = Math.signum(piece.toU() - piece.fromU()) * PIXEL;
    final double alongV = Math.signum(piece.toV() - piece.fromV()) * PIXEL;
    final double startU = piece.fromU() - alongU * band.overrun;
    final double startV = piece.fromV() - alongV * band.overrun;
    final double endU = piece.toU() + alongU * band.overrun;
    final double endV = piece.toV() + alongV * band.overrun;
    final double nearU = -alongV * band.from();
    final double nearV = alongU * band.from();
    final double farU = -alongV * band.to();
    final double farV = alongU * band.to();
    final float length = (float) (piece.length() + 2.0 * PIXEL * band.overrun);
    final float top = band.row / ROWS;
    final float bottom = (band.row + 1) / ROWS;
    vertex(buffer, entry, line, startU + nearU, startV + nearV, band.lift, 0.0f, top, light);
    vertex(buffer, entry, line, endU + nearU, endV + nearV, band.lift, length, top, light);
    vertex(buffer, entry, line, endU + farU, endV + farV, band.lift, length, bottom, light);
    vertex(buffer, entry, line, startU + farU, startV + farV, band.lift, 0.0f, bottom, light);
  }

  private static void vertex(
      final VertexConsumer buffer,
      final MatrixStack.Entry entry,
      final CutLine line,
      final double u,
      final double v,
      final double lift,
      final float textureU,
      final float textureV,
      final int light) {
    final Vec3d at = line.at(u, v, lift);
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
