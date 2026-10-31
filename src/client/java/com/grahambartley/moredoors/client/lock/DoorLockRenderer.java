package com.grahambartley.moredoors.client.lock;

import com.grahambartley.moredoors.MoreDoorsClient;
import com.grahambartley.moredoors.block.CamouflageDoorBlock;
import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.client.render.LeafSwing;
import com.grahambartley.moredoors.client.render.SlidingPanelOffsets;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.hatch.HatchBlock;
import com.grahambartley.moredoors.lock.BuiltInLocks;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.LockFace;
import com.grahambartley.moredoors.lock.LockLeaf;
import com.grahambartley.moredoors.lock.LockPlacement;
import com.grahambartley.moredoors.lock.LockSwing;
import com.grahambartley.moredoors.lock.LockableDoors;
import com.grahambartley.moredoors.lock.TrapdoorLocks;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public final class DoorLockRenderer {

  public static final double VISIBLE_RANGE = 32.0;

  private DoorLockRenderer() {}

  public static void register() {
    WorldRenderEvents.AFTER_ENTITIES.register(
        context -> {
          final ClientWorld world = context.world();
          if (world != null
              && context.matrixStack() != null
              && context.consumers() != null
              && MoreDoorsClient.serverConfig().get().locks().locksEnabled()) {
            renderAll(
                world,
                context.matrixStack(),
                context.consumers(),
                context.camera().getPos(),
                world.getTime() + context.tickCounter().getTickDelta(false));
          }
        });
  }

  private static void renderAll(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d camera,
      final double tick) {
    for (final Map.Entry<BlockPos, DoorLock> entry :
        MoreDoorsClient.doorLocks().drawable().entrySet()) {
      if (isInRange(entry.getKey(), camera)) {
        renderOne(world, matrices, consumers, camera, tick, entry.getKey(), entry.getValue());
      }
    }
  }

  private static boolean isInRange(final BlockPos pos, final Vec3d camera) {
    return pos.getSquaredDistance(camera) <= VISIBLE_RANGE * VISIBLE_RANGE;
  }

  private static void renderOne(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d camera,
      final double tick,
      final BlockPos pos,
      final DoorLock lock) {
    final BlockState state = world.getBlockState(pos);
    final MoreDoorsConfig config = MoreDoorsClient.serverConfig().get();
    if (!LockableDoors.isLockable(state)
        || !TrapdoorLocks.enforced(config, state)
        || BuiltInLocks.isBuiltIn(state.getBlock(), config)
        || (config.camouflage().hidesLock() && CamouflageDoorBlock.isShut(state))) {
      return;
    }
    if (state.getBlock() instanceof TrapdoorBlock) {
      TrapdoorLockRenderer.render(world, matrices, consumers, camera, pos, lock, state);
      return;
    }
    if (state.getBlock() instanceof HatchBlock) {
      HatchLockRenderer.render(world, matrices, consumers, camera, tick, pos, lock);
      return;
    }
    for (final LockFace face : LockFace.values()) {
      renderFace(world, matrices, consumers, camera, tick, pos, lock, state, face);
    }
  }

  private static void renderFace(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d camera,
      final double tick,
      final BlockPos pos,
      final DoorLock lock,
      final BlockState state,
      final LockFace face) {
    final Direction facing = state.get(DoorBlock.FACING);
    final Optional<LeafSwing> leafSwing = LeafSwing.firstLeafAt(world, pos);
    final boolean slides = state.getBlock() instanceof SlidingDoorBlock;
    final boolean swings = state.get(DoorBlock.OPEN) && !slides && leafSwing.isEmpty();
    final int leafWidth =
        leafSwing.map(LeafSwing::width).orElseGet(() -> LockLeaf.widthAt(world, pos));
    final Vec3d offset = LockPlacement.offsetFor(state, leafWidth, face);
    final double progress = LeafSwing.progressAt(world, pos, tick);
    final Vec3d swung =
        swings
            ? LockSwing.swing(
                offset, facing, state.get(DoorBlock.HINGE), LockPlacement.leafThickness(state))
            : leafSwing
                .map(leaf -> leaf.swing(offset, progress))
                .orElseGet(() -> offset.add(SlidingPanelOffsets.at(world, pos, tick)));
    matrices.push();
    matrices.translate(
        pos.getX() + swung.getX() - camera.getX(),
        pos.getY() + swung.getY() - camera.getY(),
        pos.getZ() + swung.getZ() - camera.getZ());
    leafSwing.ifPresent(leaf -> matrices.multiply(leaf.rotationAt(progress)));
    matrices.multiply(
        RotationAxis.POSITIVE_Y.rotationDegrees(
            -facing.asRotation()
                + face.turnDegrees()
                + LockSwing.turnDegrees(swings, facing, state.get(DoorBlock.HINGE))));
    FittedLockDrawing.draw(
        matrices,
        consumers,
        lock,
        WorldRenderer.getLightmapCoordinates(world, pos.offset(face.litFrom(facing))));
    matrices.pop();
  }
}
