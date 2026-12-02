package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.block.SlidingDoorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;

public final class SlidingDoorClearance {

  private SlidingDoorClearance() {}

  public static boolean isBlocked(
      final ServerWorld world, final BlockPos pos, final BlockState next) {
    if (!(next.getBlock() instanceof SlidingDoorBlock block)) {
      return false;
    }
    final VoxelShape shape = block.panelShape(world, pos, next);
    if (shape.isEmpty()) {
      return false;
    }
    return !world
        .getOtherEntities(
            null, shape.getBoundingBox().offset(pos), SlidingDoorClearance::isInTheWay)
        .isEmpty();
  }

  public static boolean isInTheWay(final Entity entity) {
    return !entity.isSpectator()
        && entity.isAlive()
        && (entity instanceof LivingEntity || entity.isCollidable());
  }
}
