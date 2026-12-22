package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.SlidingDoorBlock;
import com.grahambartley.heistcraft.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.SlidingDoorConfig;
import com.grahambartley.heistcraft.frame.DoorOrientation;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import com.grahambartley.heistcraft.structure.SlidingDoorLayout;
import com.grahambartley.heistcraft.structure.SlidingDoorToggle;
import java.util.function.UnaryOperator;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class SlidingTestSupport {

  public static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  public static final String STYLE = "shoji_door";
  public static final Direction FACING = Direction.NORTH;
  public static final int SHUT_COVER = 4;
  public static final int EDGE_LEFT_SHOWING_COVER = 1;

  private SlidingTestSupport() {}

  public static SlidingDoorBlock shoji() {
    return (SlidingDoorBlock) DoorTestSupport.doorNamed(STYLE);
  }

  public static BlockPos buildPocketedWall(
      final TestContext context, final int width, final int height) {
    DoorTestSupport.buildSolidWall(context, FACING);
    final BlockPos origin =
        DoorTestSupport.WALL_CENTRE.offset(
            DoorOrientation.widthDirection(FACING), width - DoorTestSupport.WALL_REACH);
    DoorTestSupport.carve(context, origin, FACING, width, height);
    return origin;
  }

  public static DoorStructure place(final TestContext context, final int width, final int height) {
    final BlockPos origin = buildPocketedWall(context, width, height);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, width, height);
    return DoorStructurePlacer.place(
            context.getWorld(),
            shoji(),
            SlidingDoorLayout.plan(context.getWorld(), opening, opening.origin()))
        .orElseThrow(
            () ->
                new IllegalStateException(
                    "A " + width + "x" + height + " shoji door should place"));
  }

  public static SlidingDoorBlockEntity entityOf(
      final TestContext context, final DoorStructure door) {
    if (context.getWorld().getBlockEntity(door.origin()) instanceof SlidingDoorBlockEntity entity) {
      return entity;
    }
    throw new IllegalStateException("The shoji door at " + door.origin() + " has no block entity");
  }

  public static ActionResult interact(final TestContext context, final BlockPos absolutePos) {
    return DoorTestSupport.interact(context, shoji().getInteractionPipeline(), absolutePos, FACING);
  }

  public static String coversOf(final TestContext context, final DoorStructure door) {
    final StringBuilder covers = new StringBuilder();
    for (int column = 0; column < door.width(); column++) {
      covers.append(DoorTestSupport.coverAt(context, door.posAt(column, 0)));
      covers.append(DoorTestSupport.isOpenAt(context, door.posAt(column, 0)) ? "o " : "s ");
    }
    return covers.toString().strip();
  }

  public static int settledCover(final DoorStructure door, final int column, final boolean open) {
    if (!open) {
      return SHUT_COVER;
    }
    final int pocketSide = door.motion() == DoorMotion.SLIDE_TOWARD_FIRST ? 0 : door.width() - 1;
    return column == pocketSide ? EDGE_LEFT_SHOWING_COVER : 0;
  }

  public static boolean isSettled(
      final TestContext context, final DoorStructure door, final boolean open) {
    for (int column = 0; column < door.width(); column++) {
      for (int row = 0; row < door.height(); row++) {
        if (DoorTestSupport.coverAt(context, door.posAt(column, row))
                != settledCover(door, column, open)
            || DoorTestSupport.isOpenAt(context, door.posAt(column, row)) != open) {
          return false;
        }
      }
    }
    return true;
  }

  public static int fullSlideTicks(final TestContext context, final DoorStructure door) {
    return SlidingDoorToggle.travelTicks(
        door, context.getWorld().getBlockState(door.origin()).getBlock());
  }

  public static void withSliding(
      final UnaryOperator<SlidingDoorConfig> change, final Runnable body) {
    final ServerConfigService service =
        ServerConfigHolder.service()
            .orElseThrow(
                () -> new IllegalStateException("A started server should have a config service"));
    final HeistCraftConfig original = service.get();
    try {
      service.update(original.withSlidingDoors(change.apply(original.slidingDoors())));
      body.run();
    } finally {
      service.update(original);
    }
  }
}
