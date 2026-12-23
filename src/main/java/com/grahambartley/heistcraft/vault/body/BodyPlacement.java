package com.grahambartley.heistcraft.vault.body;

import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import java.util.stream.Stream;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class BodyPlacement {

  private static final double REACH = 3.0;

  private BodyPlacement() {}

  public record Spot(Vec3d at, float yaw) {}

  public static Spot of(final ServerPlayerEntity player, final CountingOrderEntity guard) {
    final World world = player.getWorld();
    final Vec3d at =
        Stream.of(aimedAt(player), Vec3d.ofBottomCenter(player.getBlockPos()))
            .filter(
                spot ->
                    world.isSpaceEmpty(guard, guard.getDimensions(guard.getPose()).getBoxAt(spot)))
            .findFirst()
            .orElse(player.getPos());
    return new Spot(
        at,
        facing(
                world,
                BlockPos.ofFloored(at.add(0.0, guard.getHeight() / 2.0, 0.0)),
                player.getHorizontalFacing())
            .asRotation());
  }

  private static Vec3d aimedAt(final ServerPlayerEntity player) {
    final HitResult hit = player.raycast(REACH, 1.0f, false);
    if (!(hit instanceof BlockHitResult block) || hit.getType() == HitResult.Type.MISS) {
      return Vec3d.ofBottomCenter(BlockPos.ofFloored(hit.getPos()));
    }
    final BlockPos struck = block.getBlockPos();
    if (block.getSide() != Direction.UP) {
      return Vec3d.ofBottomCenter(struck.offset(block.getSide()));
    }
    return new Vec3d(struck.getX() + 0.5, hit.getPos().y, struck.getZ() + 0.5);
  }

  private static Direction facing(final World world, final BlockPos cell, final Direction looking) {
    final Direction across = looking.rotateYClockwise();
    return openEnds(world, cell, across) > openEnds(world, cell, looking) ? across : looking;
  }

  private static int openEnds(final World world, final BlockPos cell, final Direction along) {
    return (int)
        Stream.of(along, along.getOpposite())
            .filter(end -> !HidingPlace.closed(world, cell, end))
            .count();
  }
}
