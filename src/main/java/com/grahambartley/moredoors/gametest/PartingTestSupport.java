package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.PartingDoorBlock;
import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.door.DoorInteractionContext;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import com.grahambartley.moredoors.structure.SlidingPanel;
import net.minecraft.block.DoorBlock;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class PartingTestSupport {

  public static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  public static final String CURTAIN = "curtain_door";
  public static final String AUTOMATIC = "automatic_door";
  public static final Direction FACING = Direction.NORTH;

  private PartingTestSupport() {}

  public static PartingDoorBlock parting(final String style) {
    return (PartingDoorBlock) DoorTestSupport.doorNamed(style);
  }

  public static DoorStructure place(
      final TestContext context, final String style, final int width, final int height) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, width, height);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, width, height);
    final PartingDoorBlock block = parting(style);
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
    return parting(style)
        .getInteractionPipeline()
        .resolve(
            new DoorInteractionContext(
                context.getWorld(),
                absolutePos,
                context.getWorld().getBlockState(absolutePos),
                DoorTestSupport.survivalPlayer(context),
                new BlockHitResult(Vec3d.ofCenter(absolutePos), FACING, absolutePos, false)));
  }

  public static int coverAt(final TestContext context, final BlockPos absolutePos) {
    return context.getWorld().getBlockState(absolutePos).get(SlidingDoorBlock.COVER);
  }

  public static boolean isOpen(final TestContext context, final BlockPos absolutePos) {
    return context.getWorld().getBlockState(absolutePos).get(DoorBlock.OPEN);
  }

  public static int settledCover(final DoorStructure door, final int column, final boolean open) {
    if (!open) {
      return SlidingPanel.FULL_COVER;
    }
    if (door.isMiddleColumn(column)) {
      return door.width() == 1 ? PartingDoorBlock.ONLY_CELL_BAND_COVER : 0;
    }
    return column == 0 || column == door.width() - 1 ? PartingDoorBlock.EDGE_BAND_COVER : 0;
  }

  public static boolean isSettled(
      final TestContext context, final DoorStructure door, final boolean open) {
    for (int column = 0; column < door.width(); column++) {
      for (int row = 0; row < door.height(); row++) {
        final BlockPos pos = door.posAt(column, row);
        if (coverAt(context, pos) != settledCover(door, column, open)
            || isOpen(context, pos) != open) {
          return false;
        }
      }
    }
    return true;
  }

  public static String coversOf(final TestContext context, final DoorStructure door) {
    final StringBuilder covers = new StringBuilder();
    for (int column = 0; column < door.width(); column++) {
      covers.append(coverAt(context, door.origin().offset(door.widthDirection(), column)));
    }
    return covers.toString();
  }

  public static int fullTravelTicks(final DoorStructure door) {
    return (int)
        Math.ceil(
            ServerConfigHolder.current()
                .slidingDoors()
                .fullTravelTicks(SlidingPanel.of(door).travel()));
  }
}
