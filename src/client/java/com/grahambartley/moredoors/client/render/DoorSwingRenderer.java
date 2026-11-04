package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.structure.DoorSwing;
import com.grahambartley.moredoors.structure.SwingCell;
import com.grahambartley.moredoors.structure.SwingLeaf;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

public final class DoorSwingRenderer {

  private final ClientDoorSwings swings;
  private final Random random = Random.create();

  public DoorSwingRenderer(final ClientDoorSwings swings) {
    this.swings = swings;
  }

  public static void register(final ClientDoorSwings swings) {
    final DoorSwingRenderer renderer = new DoorSwingRenderer(swings);
    ClientTickEvents.END_WORLD_TICK.register(
        world -> CellRebuilds.rebuild(world, swings.tick(world.getTime())));
    WorldRenderEvents.AFTER_ENTITIES.register(
        context -> {
          if (context.world() != null
              && context.matrixStack() != null
              && context.consumers() != null) {
            renderer.renderAll(
                context.world(),
                context.matrixStack(),
                context.consumers(),
                context.camera().getPos(),
                context.world().getTime() + context.tickCounter().getTickDelta(false));
          }
        });
  }

  private void renderAll(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d camera,
      final double now) {
    final BlockRenderManager blocks = MinecraftClient.getInstance().getBlockRenderManager();
    for (final DoorSwing swing : swings.drawable()) {
      for (final SwingLeaf leaf : swing.leaves()) {
        for (final SwingCell cell : leaf.cells()) {
          final SwingPose pose = SwingPose.of(swing, leaf, cell, now);
          matrices.push();
          matrices.translate(
              pose.pivot().x - camera.x, pose.pivot().y - camera.y, pose.pivot().z - camera.z);
          matrices.multiply(pose.rotation());
          matrices.translate(
              cell.drawnAt().getX() - pose.pivot().x,
              cell.drawnAt().getY() - pose.pivot().y,
              cell.drawnAt().getZ() - pose.pivot().z);
          blocks
              .getModelRenderer()
              .render(
                  world,
                  SwingHiddenModel.unwrapped(blocks.getModel(cell.state())),
                  cell.state(),
                  cell.livePos(),
                  matrices,
                  consumers.getBuffer(RenderLayers.getMovingBlockLayer(cell.state())),
                  false,
                  random,
                  cell.state().getRenderingSeed(cell.livePos()),
                  OverlayTexture.DEFAULT_UV);
          matrices.pop();
        }
      }
    }
  }
}
