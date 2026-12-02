package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShapes;

public final class BookshelfDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final String BATCH = "bookshelf-doors";
  private static final int TICK_LIMIT = 40;
  private static final String STYLE = "bookshelf_door";
  private static final Direction FACING = Direction.NORTH;
  private static final double DOOR_THICKNESS = 3.0 / 16.0;

  private static DoorStructure place(final TestContext context, final int width, final int height) {
    final BlockPos origin =
        context.getAbsolutePos(DoorTestSupport.buildWall(context, FACING, width, height));
    final ActionResult placed =
        DoorTestSupport.placeDoorItem(
            context, new ItemStack(DoorTestSupport.doorNamed(STYLE)), origin, FACING);
    context.assertTrue(placed == ActionResult.SUCCESS, "the bookshelf door should place");
    return DoorStructures.at(context.getWorld(), origin).orElseThrow();
  }

  private static Box boundsAt(final TestContext context, final BlockPos pos) {
    final BlockState state = context.getWorld().getBlockState(pos);
    return state.getCollisionShape(context.getWorld(), pos).getBoundingBox();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aClosedThreeByFourDoorIsAWallOfFullBlocks(final TestContext context) {
    final DoorStructure door = place(context, 3, 4);

    for (final BlockPos pos : door.positions()) {
      context.assertEquals(
          VoxelShapes.fullCube().getBoundingBox(),
          boundsAt(context, pos),
          "closed, " + pos + " should fill its block like a bookshelf");
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOpenDoorIsAsThinAsAnyDoor(final TestContext context) {
    final DoorStructure door = place(context, 3, 2);

    DoorStructureToggle.setOpen(context.getWorld(), door, true, null);

    context.assertTrue(DoorStructureToggle.isOpen(context.getWorld(), door), "it should open");
    context.runAtTick(
        DoorTestSupport.settledAfterLongestSwing(
            context.getWorld().getBlockState(door.origin()).getBlock()),
        () -> {
          for (final BlockPos pos : door.openPositions()) {
            final Box box = boundsAt(context, pos);
            context.assertTrue(
                Math.abs(Math.min(box.getLengthX(), box.getLengthZ()) - DOOR_THICKNESS) < 1.0e-6,
                "open, " + pos + " should be a thin door once turned, not " + box);
          }
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itClosesBackIntoAFullWall(final TestContext context) {
    final DoorStructure door = place(context, 2, 3);

    DoorStructureToggle.setOpen(context.getWorld(), door, true, null);
    DoorStructureToggle.setOpen(context.getWorld(), door, false, null);

    for (final BlockPos pos : door.positions()) {
      context.assertEquals(
          VoxelShapes.fullCube().getBoundingBox(),
          boundsAt(context, pos),
          "closed again, " + pos + " should fill its block");
    }
    context.complete();
  }
}
