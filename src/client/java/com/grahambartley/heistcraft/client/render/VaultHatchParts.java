package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public final class VaultHatchParts {

  public static final double THICKNESS = 4.0 / 16.0;

  private static final double TOP = 0.5;
  private static final float FACE_UP = -90.0f;
  private static final float FACE_DOWN = 90.0f;

  private VaultHatchParts() {}

  static void render(
      final DoorStructure structure,
      final List<LeafSwing> leaves,
      final double progress,
      final double swing,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    final VertexConsumer buffer = consumers.getBuffer(TexturedRenderLayers.getEntityCutout());
    final float spin = VaultMechanism.wheelDegreesAt(progress);
    for (int index = 0; index < leaves.size(); index++) {
      final LeafSwing leaf = leaves.get(index);
      final Direction columns = index == 0 ? structure.facing() : structure.facing().getOpposite();
      final int leafWidth = structure.leafWidth(index);
      final Vec3d hinge =
          Vec3d.ofCenter(
              structure.posAt(structure.hingeColumn(index), 0).subtract(structure.origin()));
      final Vec3d across = Vec3d.of(columns.getVector());
      final Vec3d along = Vec3d.of(structure.rowDirection().getVector());
      final Vec3d centre =
          hinge
              .add(across.multiply((leafWidth - 1) / 2.0))
              .add(along.multiply((structure.height() - 1) / 2.0));
      final float scale = VaultMechanism.wheelScale(leafWidth, structure.height());
      matrices.push();
      matrices.translate(leaf.pivot().x, leaf.pivot().y, leaf.pivot().z);
      matrices.multiply(leaf.rotationAt(swing));
      matrices.translate(-leaf.pivot().x, -leaf.pivot().y, -leaf.pivot().z);
      drawFaces(buffer, matrices, centre, scale, spin, light);
      final double edge = leafWidth / 2.0 - VaultMechanism.boltDrawnAt(progress);
      for (int row = 0; row < structure.height(); row++) {
        final Vec3d at =
            centre
                .add(across.multiply(edge))
                .add(along.multiply(row - (structure.height() - 1) / 2.0))
                .add(0.0, TOP - THICKNESS / 2.0, 0.0);
        matrices.push();
        matrices.translate(at.x, at.y, at.z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-columns.asRotation()));
        matrices.translate(-0.5, -0.5, -0.5);
        draw(buffer, matrices, VaultPartsRenderer.BOLT, light);
        matrices.pop();
      }
      matrices.pop();
    }
  }

  private static void drawFaces(
      final VertexConsumer buffer,
      final MatrixStack matrices,
      final Vec3d centre,
      final float scale,
      final float spin,
      final int light) {
    final Vec3d top = centre.add(0.0, TOP, 0.0);
    final Vec3d under = centre.add(0.0, TOP - THICKNESS, 0.0);
    drawWheel(buffer, matrices, VaultPartsRenderer.COLLAR, top, FACE_UP, scale, 0.0f, light);
    drawWheel(buffer, matrices, VaultPartsRenderer.WHEEL, top, FACE_UP, scale, spin, light);
    drawWheel(buffer, matrices, VaultPartsRenderer.COLLAR, under, FACE_DOWN, scale, 0.0f, light);
    drawWheel(buffer, matrices, VaultPartsRenderer.WHEEL, under, FACE_DOWN, scale, -spin, light);
  }

  private static void drawWheel(
      final VertexConsumer buffer,
      final MatrixStack matrices,
      final Identifier part,
      final Vec3d at,
      final float facing,
      final float scale,
      final float spin,
      final int light) {
    matrices.push();
    matrices.translate(at.x, at.y, at.z);
    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(facing));
    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(spin));
    matrices.scale(scale, scale, 1.0f);
    matrices.translate(-0.5, -0.5, -0.5);
    draw(buffer, matrices, part, light);
    matrices.pop();
  }

  private static void draw(
      final VertexConsumer buffer,
      final MatrixStack matrices,
      final Identifier part,
      final int light) {
    final BakedModel model = MinecraftClient.getInstance().getBakedModelManager().getModel(part);
    final BlockModelRenderer renderer =
        MinecraftClient.getInstance().getBlockRenderManager().getModelRenderer();
    renderer.render(
        matrices.peek(), buffer, null, model, 1.0f, 1.0f, 1.0f, light, OverlayTexture.DEFAULT_UV);
  }
}
