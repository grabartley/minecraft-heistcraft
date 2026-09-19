package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.LockPlacement;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class LockPlacementGameTest implements FabricGameTest {

  private static final String BATCH = "lock-placement";
  private static final int TICK_LIMIT = 40;
  private static final double MIDDLE = 0.5;
  private static final double TOLERANCE = 1.0e-6;

  private static final Direction[] LEVEL = {
    Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
  };

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theOpeningRunsAwayFromTheSideVanillaHangsTheDoorOn(TestContext context) {
    for (final Direction facing : LEVEL) {
      for (final DoorHinge hinge : DoorHinge.values()) {
        final Direction hung = hingeSideOf(context, facing, hinge);

        context.assertTrue(
            LockPlacement.openingDirection(facing, hinge) == hung.getOpposite(),
            "A "
                + facing
                + " door hinged "
                + hinge
                + " hangs on its "
                + hung
                + " side, so it opens "
                + hung.getOpposite()
                + ", but the lock was placed toward "
                + LockPlacement.openingDirection(facing, hinge));
      }
    }
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theLockSitsJustClearOfTheLeafVanillaActuallyDraws(TestContext context) {
    for (final Direction facing : LEVEL) {
      final Box leaf = closedLeafOf(context, facing);
      final double front = leafDepthFromTheBack(leaf, facing);
      final Vec3d offset = LockPlacement.offsetFrom(facing, DoorHinge.LEFT, 1);
      final double lock =
          0.5
              + (offset.getX() - 0.5) * facing.getOffsetX()
              + (offset.getZ() - 0.5) * facing.getOffsetZ();

      context.assertTrue(
          Math.abs(lock - (front + LockPlacement.FACE_CLEARANCE)) < TOLERANCE,
          "A "
              + facing
              + " leaf is drawn out to "
              + front
              + " deep, so the lock belongs at "
              + (front + LockPlacement.FACE_CLEARANCE)
              + ", but it was placed at "
              + lock);
    }
    context.complete();
  }

  private static Box closedLeafOf(final TestContext context, final Direction facing) {
    final BlockState closed =
        Blocks.OAK_DOOR
            .getDefaultState()
            .with(DoorBlock.FACING, facing)
            .with(DoorBlock.HINGE, DoorHinge.LEFT)
            .with(DoorBlock.HALF, DoubleBlockHalf.LOWER)
            .with(DoorBlock.OPEN, false);
    context.setBlockState(LockTestSupport.LOWER_HALF, closed);

    final BlockPos absolute = context.getAbsolutePos(LockTestSupport.LOWER_HALF);
    return context
        .getWorld()
        .getBlockState(absolute)
        .getOutlineShape(context.getWorld(), absolute)
        .getBoundingBox();
  }

  private static double leafDepthFromTheBack(final Box leaf, final Direction facing) {
    return switch (facing) {
      case NORTH -> 1.0 - leaf.minZ;
      case SOUTH -> leaf.maxZ;
      case WEST -> 1.0 - leaf.minX;
      case EAST -> leaf.maxX;
      default -> throw new IllegalArgumentException(facing + " is not a level facing");
    };
  }

  private static Direction hingeSideOf(
      final TestContext context, final Direction facing, final DoorHinge hinge) {
    final BlockState open =
        Blocks.OAK_DOOR
            .getDefaultState()
            .with(DoorBlock.FACING, facing)
            .with(DoorBlock.HINGE, hinge)
            .with(DoorBlock.HALF, DoubleBlockHalf.LOWER)
            .with(DoorBlock.OPEN, true);
    context.setBlockState(LockTestSupport.LOWER_HALF, open);

    final BlockPos absolute = context.getAbsolutePos(LockTestSupport.LOWER_HALF);
    final Box leaf =
        context
            .getWorld()
            .getBlockState(absolute)
            .getOutlineShape(context.getWorld(), absolute)
            .getBoundingBox();

    if (leaf.maxX - leaf.minX < leaf.maxZ - leaf.minZ) {
      return leaf.minX < MIDDLE ? Direction.WEST : Direction.EAST;
    }
    return leaf.minZ < MIDDLE ? Direction.NORTH : Direction.SOUTH;
  }
}
