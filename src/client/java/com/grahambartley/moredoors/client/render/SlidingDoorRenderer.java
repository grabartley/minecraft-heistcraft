package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.block.RisingDoorBlock;
import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.moredoors.structure.DoorStructure;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class SlidingDoorRenderer implements BlockEntityRenderer<SlidingDoorBlockEntity> {

  private static final int CUT_MODELS_KEPT = 256;

  private final ClippedModels clippedModels = new ClippedModels(CUT_MODELS_KEPT);

  public SlidingDoorRenderer(final BlockEntityRendererFactory.Context context) {}

  @Override
  public void render(
      final SlidingDoorBlockEntity entity,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light,
      final int overlay) {
    final World world = entity.getWorld();
    if (world == null || entity.structure().isEmpty()) {
      return;
    }
    final DoorStructure structure = entity.structure().get();
    final boolean fixedHead =
        entity.getCachedState().getBlock() instanceof RisingDoorBlock rising
            && rising.hasFixedHead();
    final BlockRenderManager blocks = MinecraftClient.getInstance().getBlockRenderManager();
    final BlockPos controller = entity.getPos();
    for (final PanelPiece piece :
        PanelPieces.of(structure, entity.offsetAt(world.getTime() + tickDelta), fixedHead)) {
      final BlockState state = world.getBlockState(piece.pos());
      if (state.getBlock() instanceof SlidingDoorBlock) {
        final BakedModel model =
            clippedModels.cut(blocks.getModel(state), (float) piece.low(), (float) piece.high());
        matrices.push();
        matrices.translate(
            piece.pos().getX() - controller.getX() + piece.shift().getX(),
            piece.pos().getY() - controller.getY() + piece.shift().getY(),
            piece.pos().getZ() - controller.getZ() + piece.shift().getZ());
        blocks
            .getModelRenderer()
            .render(
                matrices.peek(),
                consumers.getBuffer(RenderLayers.getEntityBlockLayer(state, false)),
                state,
                model,
                1.0f,
                1.0f,
                1.0f,
                WorldRenderer.getLightmapCoordinates(world, piece.pos()),
                OverlayTexture.DEFAULT_UV);
        matrices.pop();
      }
    }
  }

  @Override
  public boolean rendersOutsideBoundingBox(final SlidingDoorBlockEntity entity) {
    return true;
  }
}
