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
import org.joml.Quaternionf;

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
    final Direction facing = pose.state().get(DoorBlock.FACING);
    draw(
        world,
        matrices,
        consumers,
        pose.place(LockPlacement.offsetFor(pose.state(), LockLeaf.widthAt(world, pos), face))
            .subtract(camera),
        Optional.of(pose.rotation()),
        -facing.asRotation() + face.turnDegrees(),
        pos.offset(face.litFrom(facing)),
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
        Vec3d.of(pos).add(swung).subtract(camera),
        leafSwing.map(leaf -> leaf.rotationAt(progress)),
        -facing.asRotation()
            + face.turnDegrees()
            + LockSwing.turnDegrees(swings, facing, state.get(DoorBlock.HINGE)),
        pos.offset(face.litFrom(facing)),
        lock);
  }

  private static void draw(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d fromCamera,
      final Optional<Quaternionf> leafTurn,
      final float yawDegrees,
      final BlockPos litFrom,
      final DoorLock lock) {
    matrices.push();
    matrices.translate(fromCamera.x, fromCamera.y, fromCamera.z);
    leafTurn.ifPresent(matrices::multiply);
    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yawDegrees));
    FittedLockDrawing.draw(
        matrices, consumers, lock, WorldRenderer.getLightmapCoordinates(world, litFrom));
    matrices.pop();
  }
}
