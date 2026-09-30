package com.grahambartley.moredoors.client.render;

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
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class SlidingDoorRenderer implements BlockEntityRenderer<SlidingDoorBlockEntity> {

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
    final Vec3d slide =
        SlidingPanelOffsets.slide(structure, entity.offsetAt(world.getTime() + tickDelta));
    final BlockRenderManager blocks = MinecraftClient.getInstance().getBlockRenderManager();
    final BlockPos controller = entity.getPos();
    for (final BlockPos pos : structure.positions()) {
      final BlockState state = world.getBlockState(pos);
      if (state.getBlock() instanceof SlidingDoorBlock) {
        matrices.push();
        matrices.translate(
            pos.getX() - controller.getX() + slide.getX(),
            pos.getY() - controller.getY(),
            pos.getZ() - controller.getZ() + slide.getZ());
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
                WorldRenderer.getLightmapCoordinates(world, pos),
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
