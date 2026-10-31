package com.grahambartley.moredoors.client.lock;

import com.grahambartley.moredoors.client.render.HatchSwing;
import com.grahambartley.moredoors.client.render.LeafEasing;
import com.grahambartley.moredoors.client.render.LeafSwing;
import com.grahambartley.moredoors.hatch.HatchBlock;
import com.grahambartley.moredoors.hatch.HatchBlockEntity;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.HatchLockPose;
import com.grahambartley.moredoors.lock.LockFace;
import com.grahambartley.moredoors.structure.DoorStructure;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

final class HatchLockRenderer {

  private HatchLockRenderer() {}

  static void render(
      final ClientWorld world,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Vec3d camera,
      final double tick,
      final BlockPos pos,
      final DoorLock lock) {
    if (!(world.getBlockEntity(pos) instanceof HatchBlockEntity entity)
        || entity.structure().isEmpty()) {
      return;
    }
    final DoorStructure structure = entity.structure().get();
    final LeafSwing leaf = HatchSwing.of(structure).get(0);
    final double swing =
        entity.getCachedState().getBlock() instanceof HatchBlock block
            ? LeafEasing.ofHatch(block, entity.motion().progressAt(tick))
            : 0.0;
    for (final LockFace face : LockFace.values()) {
      final HatchLockPose pose = HatchLockPose.of(structure, face);
      final Vec3d turned = leaf.swing(pose.offset(), swing);
      matrices.push();
      matrices.translate(
          pos.getX() + turned.getX() - camera.getX(),
          pos.getY() + turned.getY() - camera.getY(),
          pos.getZ() + turned.getZ() - camera.getZ());
      matrices.multiply(leaf.rotationAt(swing));
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(pose.yawDegrees()));
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pose.pitchDegrees()));
      FittedLockDrawing.draw(
          matrices,
          consumers,
          lock,
          WorldRenderer.getLightmapCoordinates(world, pos.add(BlockPos.ofFloored(turned))));
      matrices.pop();
    }
  }
}
