package com.grahambartley.heistcraft.client.lock;

import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockFace;
import com.grahambartley.heistcraft.lock.TrapdoorLockPose;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

final class TrapdoorLockRenderer {

  private TrapdoorLockRenderer() {}

  static void render(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d camera,
      final BlockPos pos,
      final DoorLock lock,
      final BlockState state) {
    for (final LockFace face : LockFace.values()) {
      final TrapdoorLockPose pose = TrapdoorLockPose.of(state, face);
      matrices.push();
      matrices.translate(
          pos.getX() + pose.offset().getX() - camera.getX(),
          pos.getY() + pose.offset().getY() - camera.getY(),
          pos.getZ() + pose.offset().getZ() - camera.getZ());
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(pose.yawDegrees()));
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pose.pitchDegrees()));
      FittedLockDrawing.draw(
          matrices,
          consumers,
          lock,
          WorldRenderer.getLightmapCoordinates(world, pose.litCell(pos)));
      matrices.pop();
    }
  }
}
