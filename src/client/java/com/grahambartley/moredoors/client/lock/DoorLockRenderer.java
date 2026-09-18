package com.grahambartley.moredoors.client.lock;

import com.grahambartley.moredoors.MoreDoorsClient;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public final class DoorLockRenderer {

  public static final double VISIBLE_RANGE = 32.0;
  public static final float HANDLE_HEIGHT = 1.0f;
  public static final float FACE_OFFSET = 0.54f;
  public static final float SCALE = 0.4f;

  private static final Map<LockMetal, ItemStack> DRAWN = new EnumMap<>(LockMetal.class);

  private DoorLockRenderer() {}

  public static void register() {
    WorldRenderEvents.AFTER_TRANSLUCENT.register(
        context -> {
          final ClientWorld world = MinecraftClient.getInstance().world;
          if (world != null
              && context.consumers() != null
              && MoreDoorsClient.serverConfig().get().locks().locksEnabled()) {
            renderAll(world, context.matrixStack(), context.consumers(), context.camera().getPos());
          }
        });
  }

  private static void renderAll(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d camera) {
    for (final Map.Entry<BlockPos, DoorLock> entry :
        MoreDoorsClient.doorLocks().drawable().entrySet()) {
      if (isInRange(entry.getKey(), camera)) {
        renderOne(world, matrices, consumers, camera, entry.getKey(), entry.getValue());
      }
    }
  }

  private static boolean isInRange(final BlockPos pos, final Vec3d camera) {
    return pos.getSquaredDistance(camera) <= VISIBLE_RANGE * VISIBLE_RANGE;
  }

  private static ItemStack drawnFor(final LockMetal metal) {
    return DRAWN.computeIfAbsent(metal, absent -> new ItemStack(LockItems.lock(absent)));
  }

  private static void renderOne(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d camera,
      final BlockPos pos,
      final DoorLock lock) {
    final BlockState state = world.getBlockState(pos);
    if (!(state.getBlock() instanceof DoorBlock) || state.get(DoorBlock.OPEN)) {
      return;
    }
    final Direction facing = state.get(DoorBlock.FACING);
    matrices.push();
    matrices.translate(
        pos.getX() + 0.5 + facing.getOffsetX() * FACE_OFFSET - camera.getX(),
        pos.getY() + HANDLE_HEIGHT - camera.getY(),
        pos.getZ() + 0.5 + facing.getOffsetZ() * FACE_OFFSET - camera.getZ());
    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-facing.asRotation()));
    matrices.scale(SCALE, SCALE, SCALE);
    MinecraftClient.getInstance()
        .getItemRenderer()
        .renderItem(
            drawnFor(lock.metal()),
            ModelTransformationMode.FIXED,
            WorldRenderer.getLightmapCoordinates(world, pos.offset(facing)),
            OverlayTexture.DEFAULT_UV,
            matrices,
            consumers,
            world,
            0);
    matrices.pop();
  }
}
