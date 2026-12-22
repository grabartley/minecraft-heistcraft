package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.gametest.RisingTestSupport;
import com.grahambartley.heistcraft.gametest.SlidingTestSupport;
import com.grahambartley.heistcraft.lock.LockFace;
import com.grahambartley.heistcraft.lock.LockPlacement;
import com.grahambartley.heistcraft.lock.LockSwing;
import java.util.ArrayList;
import java.util.List;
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

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSlidingOrRisingPanelCarriesALockJustClearOfEachOfItsFaces(TestContext context) {
    for (final String style : List.of(SlidingTestSupport.STYLE, RisingTestSupport.ROLLER_SHUTTER)) {
      for (final Direction facing : LEVEL) {
        final BlockState cell =
            DoorTestSupport.doorNamed(style).getDefaultState().with(DoorBlock.FACING, facing);
        context.setBlockState(LockTestSupport.LOWER_HALF, cell);
        final BlockPos absolute = context.getAbsolutePos(LockTestSupport.LOWER_HALF);
        final Box panel =
            context
                .getWorld()
                .getBlockState(absolute)
                .getOutlineShape(context.getWorld(), absolute)
                .getBoundingBox();
        final double panelFront =
            Math.max(
                towardFacing(panel.minX, panel.minZ, facing),
                towardFacing(panel.maxX, panel.maxZ, facing));
        final double panelBack =
            Math.min(
                towardFacing(panel.minX, panel.minZ, facing),
                towardFacing(panel.maxX, panel.maxZ, facing));
        for (final LockFace face : LockFace.values()) {
          final Vec3d lock =
              LockPlacement.offsetFor(cell.with(DoorBlock.HINGE, DoorHinge.LEFT), 1, face);
          final double depth = towardFacing(lock.getX(), lock.getZ(), facing);
          final double expected =
              face == LockFace.FRONT
                  ? panelFront + LockPlacement.FACE_CLEARANCE
                  : panelBack - LockPlacement.FACE_CLEARANCE;
          context.assertTrue(
              Math.abs(depth - expected) < TOLERANCE,
              "A "
                  + facing
                  + " "
                  + style
                  + " panel is drawn from "
                  + panelBack
                  + " to "
                  + panelFront
                  + ", so its "
                  + face
                  + " lock belongs at "
                  + expected
                  + ", but it was placed at "
                  + depth);
        }
      }
    }
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOpenDoorCarriesALockJustClearOfEachFaceOfTheLeafVanillaDraws(TestContext context) {
    for (final Direction facing : LEVEL) {
      for (final DoorHinge hinge : DoorHinge.values()) {
        final Box leaf = openLeafOf(context, facing, hinge);
        final boolean thinAlongX = leaf.maxX - leaf.minX < leaf.maxZ - leaf.minZ;
        final List<Double> faces = new ArrayList<>();
        for (final LockFace face : LockFace.values()) {
          final Vec3d lock =
              LockSwing.swing(LockPlacement.offsetFrom(facing, hinge, 1, face), facing, hinge);
          final double across = thinAlongX ? lock.getX() : lock.getZ();
          final double along = thinAlongX ? lock.getZ() : lock.getX();
          final double alongMin = thinAlongX ? leaf.minZ : leaf.minX;
          final double alongMax = thinAlongX ? leaf.maxZ : leaf.maxX;

          context.assertTrue(
              along > alongMin && along < alongMax,
              "An open "
                  + facing
                  + " "
                  + hinge
                  + " door put its "
                  + face
                  + " lock at "
                  + along
                  + ", off the leaf that spans "
                  + alongMin
                  + " to "
                  + alongMax);
          faces.add(across);
        }
        final double lower = (thinAlongX ? leaf.minX : leaf.minZ) - LockPlacement.FACE_CLEARANCE;
        final double upper = (thinAlongX ? leaf.maxX : leaf.maxZ) + LockPlacement.FACE_CLEARANCE;
        final double first = Math.min(faces.get(0), faces.get(1));
        final double second = Math.max(faces.get(0), faces.get(1));

        context.assertTrue(
            Math.abs(first - lower) < TOLERANCE && Math.abs(second - upper) < TOLERANCE,
            "An open "
                + facing
                + " "
                + hinge
                + " leaf is drawn between "
                + (lower + LockPlacement.FACE_CLEARANCE)
                + " and "
                + (upper - LockPlacement.FACE_CLEARANCE)
                + ", so its locks belong at "
                + lower
                + " and "
                + upper
                + ", but they were placed at "
                + first
                + " and "
                + second);
      }
    }
    context.complete();
  }

  private static Box openLeafOf(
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
    return context
        .getWorld()
        .getBlockState(absolute)
        .getOutlineShape(context.getWorld(), absolute)
        .getBoundingBox();
  }

  private static double towardFacing(final double x, final double z, final Direction facing) {
    return 0.5 + (x - 0.5) * facing.getOffsetX() + (z - 0.5) * facing.getOffsetZ();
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
