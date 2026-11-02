package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.RisingDoorBlock;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.gametest.lock.LockTestSupport;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import com.grahambartley.moredoors.structure.SlidingPanel;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class RisingTestSupport {

  public static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  public static final String PORTCULLIS = "portcullis_door";
  public static final String ROLLER_SHUTTER = "roller_shutter_door";
  public static final Direction FACING = Direction.NORTH;
  public static final int SHUT_COVER = SlidingPanel.FULL_COVER;
  public static final int STOWED_BAND_COVER = 1;

  private RisingTestSupport() {}

  public static RisingDoorBlock rising(final String style) {
    return (RisingDoorBlock) DoorTestSupport.doorNamed(style);
  }

  public static DoorStructure place(
      final TestContext context, final String style, final int width, final int height) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, width, height);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, width, height);
    final RisingDoorBlock block = rising(style);
    return DoorStructurePlacer.place(
            context.getWorld(),
            block,
            block.planStructure(context.getWorld(), opening, true, opening.origin()))
        .orElseThrow(
            () ->
                new IllegalStateException(
                    "A " + width + "x" + height + " " + style + " should place"));
  }

  public static ActionResult interact(
      final TestContext context, final String style, final BlockPos absolutePos) {
    return DoorTestSupport.interact(
        context, rising(style).getInteractionPipeline(), absolutePos, FACING);
  }

  public static boolean isSettled(
      final TestContext context, final DoorStructure door, final boolean open) {
    for (int column = 0; column < door.width(); column++) {
      for (int row = 0; row < door.height(); row++) {
        final BlockPos pos = door.posAt(column, row);
        if (DoorTestSupport.coverAt(context, pos) != settledCover(door, row, open)
            || DoorTestSupport.isOpenAt(context, pos) != open) {
          return false;
        }
      }
    }
    return true;
  }

  public static int settledCover(final DoorStructure door, final int row, final boolean open) {
    if (!open) {
      return SHUT_COVER;
    }
    return row == door.height() - 1 ? STOWED_BAND_COVER : 0;
  }

  public static String coversOf(final TestContext context, final DoorStructure door) {
    final StringBuilder covers = new StringBuilder();
    for (int row = door.height() - 1; row >= 0; row--) {
      for (int column = 0; column < door.width(); column++) {
        covers.append(DoorTestSupport.coverAt(context, door.posAt(column, row)));
      }
      covers.append(row > 0 ? "/" : "");
    }
    return covers.toString();
  }

  public static int fullRiseTicks(final DoorStructure door) {
    return (int)
        Math.ceil(
            ServerConfigHolder.current()
                .slidingDoors()
                .fullTravelTicks(SlidingPanel.of(door).travel()));
  }
}
