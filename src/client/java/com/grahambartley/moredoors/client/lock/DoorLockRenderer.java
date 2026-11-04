package com.grahambartley.moredoors.client.lock;

import com.grahambartley.moredoors.MoreDoorsClient;
import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.client.render.LeafSwing;
import com.grahambartley.moredoors.client.render.SlidingPanelOffsets;
import com.grahambartley.moredoors.client.render.SwingPose;
import com.grahambartley.moredoors.hatch.HatchBlock;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.LockFace;
import com.grahambartley.moredoors.lock.LockLeaf;
import com.grahambartley.moredoors.lock.LockPlacement;
import com.grahambartley.moredoors.lock.LockSwing;
import com.grahambartley.moredoors.lock.LockVisibility;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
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
    if (!LockVisibility.isDrawn(state, MoreDoorsClient.serverConfig().get())) {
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

  private static void renderSwinging(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d camera,
      final BlockPos pos,
      final DoorLock lock,
      final LockFace face,
      final SwingPose pose) {
    final Vec3d offset = LockPlacement.offsetFor(pose.state(), LockLeaf.widthAt(world, pos), face);
    draw(
        world,
        matrices,
        consumers,
        placed -> {
          placed.translate(-camera.x, -camera.y, -camera.z);
          pose.applyTo(placed);
          placed.translate(offset.x, offset.y, offset.z);
        },
        pose.state().get(DoorBlock.FACING),
        face,
        0.0f,
        pos,
        lock);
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
    final Optional<SwingPose> swingPose = MoreDoorsClient.doorSwings().poseAt(pos, tick);
    if (swingPose.isPresent()) {
      renderSwinging(world, matrices, consumers, camera, pos, lock, face, swingPose.get());
      return;
    }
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
    draw(
        world,
        matrices,
        consumers,
        placed -> {
          final Vec3d fromCamera = Vec3d.of(pos).add(swung).subtract(camera);
          placed.translate(fromCamera.x, fromCamera.y, fromCamera.z);
          leafSwing.ifPresent(leaf -> placed.multiply(leaf.rotationAt(progress)));
        },
        facing,
        face,
        LockSwing.turnDegrees(swings, facing, state.get(DoorBlock.HINGE)),
        pos,
        lock);
  }

  private static void draw(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Consumer<MatrixStack> place,
      final Direction facing,
      final LockFace face,
      final float swungDegrees,
      final BlockPos pos,
      final DoorLock lock) {
    matrices.push();
    place.accept(matrices);
    matrices.multiply(
        RotationAxis.POSITIVE_Y.rotationDegrees(
            -facing.asRotation() + face.turnDegrees() + swungDegrees));
    FittedLockDrawing.draw(
        matrices,
        consumers,
        lock,
        WorldRenderer.getLightmapCoordinates(world, pos.offset(face.litFrom(facing))));
    matrices.pop();
  }
}
