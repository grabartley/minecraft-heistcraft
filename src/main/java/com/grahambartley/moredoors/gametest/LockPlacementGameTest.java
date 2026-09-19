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

public final class LockPlacementGameTest implements FabricGameTest {

  private static final String BATCH = "lock-placement";
  private static final int TICK_LIMIT = 40;
  private static final BlockPos DOOR = new BlockPos(2, 1, 2);
  private static final double MIDDLE = 0.5;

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

  private static Direction hingeSideOf(
      final TestContext context, final Direction facing, final DoorHinge hinge) {
    final BlockState open =
        Blocks.OAK_DOOR
            .getDefaultState()
            .with(DoorBlock.FACING, facing)
            .with(DoorBlock.HINGE, hinge)
            .with(DoorBlock.HALF, DoubleBlockHalf.LOWER)
            .with(DoorBlock.OPEN, true);
    context.setBlockState(DOOR, open);

    final BlockPos absolute = context.getAbsolutePos(DOOR);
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
