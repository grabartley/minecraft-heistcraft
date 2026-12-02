package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.hatch.HatchBlock;
import com.grahambartley.heistcraft.hatch.HatchBlockEntity;
import com.grahambartley.heistcraft.hatch.VaultHatchBlock;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.List;
import net.minecraft.block.BlockState;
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
import net.minecraft.world.World;

public final class HatchRenderer implements BlockEntityRenderer<HatchBlockEntity> {

  private static final double HALF_WAY = 0.5;

  public HatchRenderer(final BlockEntityRendererFactory.Context context) {}

  @Override
  public void render(
      final HatchBlockEntity entity,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light,
      final int overlay) {
    final World world = entity.getWorld();
    if (world == null
        || entity.structure().isEmpty()
        || !(entity.getCachedState().getBlock() instanceof HatchBlock block)) {
      return;
    }
    final DoorStructure structure = entity.structure().get();
    final List<LeafSwing> leaves = HatchSwing.of(structure);
    final double progress = entity.motion().progressAt(world.getTime() + tickDelta);
    final double swing = entity.shownAt(world.getTime() + tickDelta);
    final BlockPos controller = entity.getPos();
    final BlockRenderManager blocks = MinecraftClient.getInstance().getBlockRenderManager();
    for (int column = 0; column < structure.width(); column++) {
      final LeafSwing leaf = leaves.get(structure.leafOf(column));
      for (int row = 0; row < structure.height(); row++) {
        final BlockPos closed = structure.posAt(column, row);
        final BlockState state = block.closedCell(structure, column, row);
        final int cellLight =
            WorldRenderer.getLightmapCoordinates(
                world, swing < HALF_WAY ? closed : structure.openPosAt(column, row));
        matrices.push();
        matrices.translate(leaf.pivot().x, leaf.pivot().y, leaf.pivot().z);
        matrices.multiply(leaf.rotationAt(swing));
        matrices.translate(
            closed.getX() - controller.getX() - leaf.pivot().x,
            closed.getY() - controller.getY() - leaf.pivot().y,
            closed.getZ() - controller.getZ() - leaf.pivot().z);
        draw(blocks, state, matrices, consumers, cellLight);
        matrices.pop();
        if (swing > 0.0 && structure.keepsClosedCell(column, row)) {
          matrices.push();
          matrices.translate(
              closed.getX() - controller.getX(),
              closed.getY() - controller.getY(),
              closed.getZ() - controller.getZ());
          draw(blocks, state.with(HatchBlock.OPEN, true), matrices, consumers, cellLight);
          matrices.pop();
        }
      }
    }
    final int partLight = WorldRenderer.getLightmapCoordinates(world, controller);
    if (block instanceof VaultHatchBlock) {
      VaultHatchParts.render(structure, leaves, progress, swing, matrices, consumers, partLight);
    } else {
      HatchHandles.render(block, structure, leaves, swing, matrices, consumers, partLight);
    }
  }

  private static void draw(
      final BlockRenderManager blocks,
      final BlockState state,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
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
            light,
            OverlayTexture.DEFAULT_UV);
  }

  @Override
  public boolean rendersOutsideBoundingBox(final HatchBlockEntity entity) {
    return true;
  }
}
