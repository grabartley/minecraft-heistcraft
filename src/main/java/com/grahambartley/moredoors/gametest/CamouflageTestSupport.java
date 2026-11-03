package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.camouflage.CamouflageLooks;
import com.grahambartley.moredoors.frame.DoorOrientation;
import com.grahambartley.moredoors.gametest.lock.LockTestSupport;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructures;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class CamouflageTestSupport {

  public static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  public static final Direction FACING = Direction.NORTH;
  public static final String STYLE = "camouflage_door";

  private CamouflageTestSupport() {}

  public static BlockPos jambOfFirstColumn(final BlockPos origin, final int row) {
    return origin.offset(DoorOrientation.widthDirection(FACING).getOpposite()).up(row);
  }

  public static BlockPos jambOfLastColumn(final BlockPos origin, final int width, final int row) {
    return origin.offset(DoorOrientation.widthDirection(FACING), width).up(row);
  }

  public static void paintJambs(
      final TestContext context,
      final BlockPos origin,
      final int width,
      final int height,
      final Block block) {
    for (int row = 0; row < height; row++) {
      context.setBlockState(jambOfFirstColumn(origin, row), block);
      context.setBlockState(jambOfLastColumn(origin, width, row), block);
    }
  }

  public static DoorStructure place(final TestContext context, final BlockPos origin) {
    final BlockPos absolute = context.getAbsolutePos(origin);
    final ActionResult placed =
        DoorTestSupport.placeDoorItem(
            context, new ItemStack(DoorTestSupport.doorNamed(STYLE)), absolute, FACING);
    context.assertTrue(placed == ActionResult.SUCCESS, "the camouflage door should place");
    return DoorStructures.at(context.getWorld(), absolute).orElseThrow();
  }

  public static DoorStructure placeIn(
      final TestContext context, final int width, final int height) {
    return place(context, DoorTestSupport.buildWall(context, FACING, width, height));
  }

  public static BlockState lookAt(final TestContext context, final BlockPos absolute) {
    return CamouflageLooks.lookAt(context.getWorld(), absolute).orElseThrow();
  }
}
