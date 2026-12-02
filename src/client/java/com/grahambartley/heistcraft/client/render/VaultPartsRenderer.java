package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.HeistCraft;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public final class VaultPartsRenderer {

  public static final Identifier WHEEL =
      Identifier.of(HeistCraft.MOD_ID, "block/mechanism/vault_wheel");
  public static final Identifier COLLAR =
      Identifier.of(HeistCraft.MOD_ID, "block/mechanism/vault_collar");
  public static final Identifier BOLT =
      Identifier.of(HeistCraft.MOD_ID, "block/mechanism/vault_bolt");

  private static final double FACE = 0.5;
  private static final double THICKNESS = 3.0 / 16.0;

  private VaultPartsRenderer() {}

  public static void render(
      final DoorStructure structure,
      final List<LeafSwing> leaves,
      final double progress,
      final double swing,
      final BlockPos controller,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    final BlockModelRenderer renderer =
        MinecraftClient.getInstance().getBlockRenderManager().getModelRenderer();
    final BakedModel wheel = MinecraftClient.getInstance().getBakedModelManager().getModel(WHEEL);
    final BakedModel collar = MinecraftClient.getInstance().getBakedModelManager().getModel(COLLAR);
    final BakedModel bolt = MinecraftClient.getInstance().getBakedModelManager().getModel(BOLT);
    final VertexConsumer buffer = consumers.getBuffer(TexturedRenderLayers.getEntityCutout());
    final Direction width = structure.widthDirection();
    final Direction outward = structure.outward();
    for (int index = 0; index < leaves.size(); index++) {
      final LeafSwing leaf = leaves.get(index);
      final int leafWidth = structure.leafWidth(index);
      final double along = index == 0 ? 1.0 : -1.0;
      final Vec3d hinge =
          Vec3d.ofCenter(structure.posAt(structure.hingeColumn(index), 0).subtract(controller));
      final Vec3d centre =
          hinge
              .add(Vec3d.of(width.getVector()).multiply(along * (leafWidth - 1) / 2.0))
              .add(0.0, (structure.height() - 1) / 2.0, 0.0);
      matrices.push();
      matrices.translate(leaf.pivot().x, leaf.pivot().y, leaf.pivot().z);
      matrices.multiply(leaf.rotationAt(swing));
      matrices.translate(-leaf.pivot().x, -leaf.pivot().y, -leaf.pivot().z);
      final float scale = VaultMechanism.wheelScale(leafWidth, structure.height());
      final float spin = VaultMechanism.wheelDegreesAt(progress);
      drawWheel(
          renderer, collar, buffer, matrices, centre, outward, outward, FACE, scale, 0.0f, light);
      drawWheel(
          renderer, wheel, buffer, matrices, centre, outward, outward, FACE, scale, spin, light);
      final double back = FACE - THICKNESS;
      final Direction inward = outward.getOpposite();
      drawWheel(
          renderer, collar, buffer, matrices, centre, outward, inward, back, scale, 0.0f, light);
      drawWheel(
          renderer, wheel, buffer, matrices, centre, outward, inward, back, scale, -spin, light);
      final double edge = along * leafWidth / 2.0 - along * VaultMechanism.boltDrawnAt(progress);
      for (int row = 0; row < structure.height(); row++) {
        final Vec3d at =
            centre
                .add(Vec3d.of(width.getVector()).multiply(edge))
                .add(0.0, row - (structure.height() - 1) / 2.0, 0.0)
                .add(Vec3d.of(outward.getVector()).multiply(FACE - THICKNESS / 2.0));
        matrices.push();
        matrices.translate(at.x, at.y, at.z);
        matrices.multiply(
            RotationAxis.POSITIVE_Y.rotationDegrees(
                -(index == 0 ? width : width.getOpposite()).asRotation()));
        matrices.translate(-0.5, -0.5, -0.5);
        draw(renderer, bolt, buffer, matrices, light);
        matrices.pop();
      }
      matrices.pop();
    }
  }

  private static void drawWheel(
      final BlockModelRenderer renderer,
      final BakedModel part,
      final VertexConsumer buffer,
      final MatrixStack matrices,
      final Vec3d centre,
      final Direction outward,
      final Direction facing,
      final double reach,
      final float scale,
      final float spin,
      final int light) {
    matrices.push();
    final Vec3d at = centre.add(Vec3d.of(outward.getVector()).multiply(reach));
    matrices.translate(at.x, at.y, at.z);
    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-facing.asRotation()));
    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(spin));
    matrices.scale(scale, scale, 1.0f);
    matrices.translate(-0.5, -0.5, -0.5);
    draw(renderer, part, buffer, matrices, light);
    matrices.pop();
  }

  private static void draw(
      final BlockModelRenderer renderer,
      final BakedModel model,
      final VertexConsumer buffer,
      final MatrixStack matrices,
      final int light) {
    renderer.render(
        matrices.peek(), buffer, null, model, 1.0f, 1.0f, 1.0f, light, OverlayTexture.DEFAULT_UV);
  }
}
