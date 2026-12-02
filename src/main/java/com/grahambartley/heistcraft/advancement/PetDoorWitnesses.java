package com.grahambartley.heistcraft.advancement;

import com.grahambartley.heistcraft.block.PetDoorBlock;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class PetDoorWitnesses {

  public static final double WATCHING_DISTANCE = 16.0;

  private PetDoorWitnesses() {}

  public static void credit(final ServerWorld world, final BlockPos flap) {
    for (final ServerPlayerEntity player : world.getPlayers(player -> sees(world, player, flap))) {
      ModCriteria.MILESTONE.trigger(player, DoorMilestone.PET_DOOR_SEEN);
    }
  }

  private static boolean sees(
      final ServerWorld world, final ServerPlayerEntity player, final BlockPos flap) {
    final Vec3d eyes = player.getEyePos();
    final Vec3d target = Vec3d.ofCenter(flap);
    if (player.isSpectator()
        || eyes.squaredDistanceTo(target) > WATCHING_DISTANCE * WATCHING_DISTANCE) {
      return false;
    }
    final BlockHitResult sight =
        world.raycast(
            new RaycastContext(
                eyes,
                target,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                player));
    return sight.getType() == HitResult.Type.MISS
        || world.getBlockState(sight.getBlockPos()).getBlock() instanceof PetDoorBlock;
  }
}
