package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.block.entity.DyedCell;
import com.grahambartley.moredoors.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.moredoors.client.registry.DyedDoorTints;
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
  private static final float CHANNEL = 255.0f;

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
    if (world == null
        || entity.structure().isEmpty()
        || !(entity.getCachedState().getBlock() instanceof SlidingDoorBlock door)) {
      return;
    }
    final DoorStructure structure = entity.structure().get();
    final BlockRenderManager blocks = MinecraftClient.getInstance().getBlockRenderManager();
    final BlockPos controller = entity.getPos();
    for (final PanelPiece piece :
        PanelPieces.of(
            structure,
            SlidingPanelOffsets.drawnOffset(entity, world.getTime() + tickDelta),
            door.headDepth())) {
      final BlockState state = world.getBlockState(piece.pos());
      if (state.getBlock() instanceof SlidingDoorBlock) {
        final BakedModel model = clippedModels.cut(blocks.getModel(state), piece.cut());
        final int tint = tintOf(world, piece);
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
                (tint >> 16 & 0xFF) / CHANNEL,
                (tint >> 8 & 0xFF) / CHANNEL,
                (tint & 0xFF) / CHANNEL,
                WorldRenderer.getLightmapCoordinates(world, piece.pos()),
                OverlayTexture.DEFAULT_UV);
        matrices.pop();
      }
    }
  }

  private static int tintOf(final World world, final PanelPiece piece) {
    return !piece.fixed() && world.getBlockEntity(piece.pos()) instanceof DyedCell cell
        ? DyedDoorTints.blockTint(cell.dye())
        : DyedDoorTints.UNTINTED;
  }

  @Override
  public boolean rendersOutsideBoundingBox(final SlidingDoorBlockEntity entity) {
    return true;
  }
}
