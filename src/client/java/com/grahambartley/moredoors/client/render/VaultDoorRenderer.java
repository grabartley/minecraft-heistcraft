package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.block.VaultDoorBlock;
import com.grahambartley.moredoors.block.entity.VaultDoorBlockEntity;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;

public final class VaultDoorRenderer implements BlockEntityRenderer<VaultDoorBlockEntity> {

  public VaultDoorRenderer(final BlockEntityRendererFactory.Context context) {}

  @Override
  public void render(
      final VaultDoorBlockEntity entity,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light,
      final int overlay) {
    final World world = entity.getWorld();
    if (world == null
        || entity.structure().isEmpty()
        || !(entity.getCachedState().getBlock() instanceof VaultDoorBlock block)) {
      return;
    }
    final DoorStructure structure = entity.structure().get();
    final List<VaultLeafSwing> leaves = VaultLeafSwing.of(block, structure);
    final double progress = entity.motion().progressAt(world.getTime() + tickDelta);
    final BlockRenderManager blocks = MinecraftClient.getInstance().getBlockRenderManager();
    final BlockPos controller = entity.getPos();
    for (int column = 0; column < structure.width(); column++) {
      final VaultLeafSwing leaf = leaves.get(structure.leafOf(column));
      for (int row = 0; row < structure.height(); row++) {
        final BlockPos closed = structure.posAt(column, row);
        final BlockState state =
            DoorStructurePlacer.stateFor(block, structure, column, row).with(DoorBlock.OPEN, false);
        matrices.push();
        matrices.translate(leaf.pivot().x, leaf.pivot().y, leaf.pivot().z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(leaf.degreesAt(progress)));
        matrices.translate(
            closed.getX() - controller.getX() - leaf.pivot().x,
            closed.getY() - controller.getY() - leaf.pivot().y,
            closed.getZ() - controller.getZ() - leaf.pivot().z);
        blocks
            .getModelRenderer()
            .render(
                matrices.peek(),
                consumers.getBuffer(RenderLayers.getEntityBlockLayer(state, false)),
                state,
                blocks.getModel(state),
                1.0f,
                1.0f,
                1.0f,
                WorldRenderer.getLightmapCoordinates(world, closed),
                OverlayTexture.DEFAULT_UV);
        matrices.pop();
      }
    }
  }

  @Override
  public boolean rendersOutsideBoundingBox(final VaultDoorBlockEntity entity) {
    return true;
  }
}
