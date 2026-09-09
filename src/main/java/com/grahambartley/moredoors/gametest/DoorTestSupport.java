package com.grahambartley.moredoors.gametest;

import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class DoorTestSupport {

  private DoorTestSupport() {}

  public static void placeDoor(
      final TestContext context, final DoorBlock door, final BlockPos lowerPos) {
    final BlockState lower =
        door.getDefaultState()
            .with(DoorBlock.FACING, Direction.NORTH)
            .with(DoorBlock.HALF, DoubleBlockHalf.LOWER);

    context.setBlockState(lowerPos, lower);
    context.setBlockState(lowerPos.up(), lower.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
  }

  public static boolean isOpen(final TestContext context, final BlockPos pos) {
    return context.getBlockState(pos).get(DoorBlock.OPEN);
  }

  public static PlayerEntity survivalPlayer(final TestContext context) {
    return context.createMockPlayer(GameMode.SURVIVAL);
  }

  public static BlockHitResult hitOn(final TestContext context, final BlockPos relativePos) {
    final BlockPos absolutePos = context.getAbsolutePos(relativePos);
    return new BlockHitResult(Vec3d.ofCenter(absolutePos), Direction.NORTH, absolutePos, false);
  }
}
