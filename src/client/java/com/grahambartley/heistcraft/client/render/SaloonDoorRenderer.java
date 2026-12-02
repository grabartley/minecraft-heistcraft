package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import com.grahambartley.heistcraft.block.SaloonHinge;
import com.grahambartley.heistcraft.block.SaloonSwing;
import com.grahambartley.heistcraft.block.entity.SaloonDoorBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public final class SaloonDoorRenderer implements BlockEntityRenderer<SaloonDoorBlockEntity> {

  private final Random random = Random.create();

  public SaloonDoorRenderer(final BlockEntityRendererFactory.Context context) {}

  @Override
  public void render(
      final SaloonDoorBlockEntity entity,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light,
      final int overlay) {
    final World world = entity.getWorld();
    final BlockState lower = entity.getCachedState();
    if (world == null || !(lower.getBlock() instanceof SaloonDoorBlock)) {
      return;
    }
    final Vec3d pivot = SaloonHinge.pivot(lower.get(DoorBlock.FACING), lower.get(DoorBlock.HINGE));
    final float degrees = entity.degreesAt(world.getTime() + tickDelta);
    final BlockState resting =
        lower.with(SaloonDoorBlock.SWING, SaloonSwing.RESTING).with(DoorBlock.OPEN, false);
    final BlockRenderManager blocks = MinecraftClient.getInstance().getBlockRenderManager();
    for (final DoubleBlockHalf half : DoubleBlockHalf.values()) {
      final BlockState state = resting.with(DoorBlock.HALF, half);
      final BlockPos at = half == DoubleBlockHalf.LOWER ? entity.getPos() : entity.getPos().up();
      matrices.push();
      matrices.translate(pivot.x, pivot.y, pivot.z);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(degrees));
      matrices.translate(-pivot.x, at.getY() - entity.getPos().getY() - pivot.y, -pivot.z);
      blocks
          .getModelRenderer()
          .render(
              world,
              blocks.getModel(state),
              state,
              at,
              matrices,
              consumers.getBuffer(RenderLayers.getMovingBlockLayer(state)),
              false,
              random,
              state.getRenderingSeed(at),
              OverlayTexture.DEFAULT_UV);
      matrices.pop();
    }
  }
}
