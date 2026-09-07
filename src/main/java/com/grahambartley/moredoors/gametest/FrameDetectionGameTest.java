package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.frame.DoorOrientation;
import com.grahambartley.moredoors.frame.FrameDetector;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.frame.OpeningSpace;
import com.grahambartley.moredoors.frame.WorldOpeningSpace;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class FrameDetectionGameTest implements FabricGameTest {

  private static final String TEMPLATE = "more-doors:frame_pad";
  private static final String BATCH = "frame-detection";
  private static final int TICK_LIMIT = 20;

  private static final BlockPos WALL_CENTRE = new BlockPos(4, 0, 4);
  private static final int WALL_REACH = 4;
  private static final int WALL_HEIGHT = 6;

  private static final FrameDetector DETECTOR = new FrameDetector(MultiBlockConfig.DEFAULT);

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aVanillaSizedDoorwayIsDetectedInARealWall(TestContext context) {
    assertDetects(context, Direction.NORTH, 1, 2);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theLargestSupportedOpeningIsDetectedInARealWall(TestContext context) {
    assertDetects(
        context,
        Direction.NORTH,
        MultiBlockConfig.MAX_DOOR_WIDTH,
        MultiBlockConfig.MAX_DOOR_HEIGHT);
    context.complete();
  }

  @CustomTestProvider
  public Collection<TestFunction> detectsFromEveryApproachAngle() {
    return List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST).stream()
        .map(
            facing ->
                new TestFunction(
                    BATCH,
                    "framedetectiongametest.detectsfacing." + facing.asString(),
                    TEMPLATE,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> {
                      assertDetects(context, facing, 3, 3);
                      context.complete();
                    }))
        .toList();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anArchedOpeningIsCutToItsShortestColumn(TestContext context) {
    final Direction facing = Direction.NORTH;
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos origin = buildWall(context, facing, 3, 3);
    carve(context, origin.offset(widthDirection), facing, 1, 5);
    carve(context, origin.offset(widthDirection, 2).up(3), facing, 1, 1);

    assertOpening(context, detect(context, origin, facing), origin, facing, 3, 3);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aGapTooShortToWalkThroughIsNotADoorway(TestContext context) {
    final BlockPos origin = buildWall(context, Direction.NORTH, 3, 1);

    context.assertTrue(
        detect(context, origin, Direction.NORTH).isEmpty(),
        "A one block high gap should not be mistaken for a doorway");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void plantsInTheDoorwayDoNotBoundTheOpening(TestContext context) {
    final Direction facing = Direction.NORTH;
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos origin = buildWall(context, facing, 3, 3);
    context.setBlockState(origin, Blocks.SHORT_GRASS);
    context.setBlockState(origin.offset(widthDirection, 2), Blocks.SNOW);

    assertOpening(context, detect(context, origin, facing), origin, facing, 3, 3);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBlockStandingInTheDoorwayBoundsTheOpening(TestContext context) {
    final Direction facing = Direction.NORTH;
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos origin = buildWall(context, facing, 3, 3);
    context.setBlockState(origin.offset(widthDirection, 2), Blocks.GLASS);

    assertOpening(context, detect(context, origin, facing), origin, facing, 2, 3);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorAlreadyStandingInTheOpeningBoundsIt(TestContext context) {
    final Direction facing = Direction.NORTH;
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos origin = buildWall(context, facing, 3, 3);
    DoorTestSupport.placeDoor(context, (net.minecraft.block.DoorBlock) Blocks.OAK_DOOR, origin);

    assertOpening(
        context,
        detect(context, origin.offset(widthDirection), facing),
        origin.offset(widthDirection),
        facing,
        2,
        3);
    context.complete();
  }

  private static void assertDetects(
      final TestContext context, final Direction facing, final int width, final int height) {
    final BlockPos origin = buildWall(context, facing, width, height);

    assertOpening(context, detect(context, origin, facing), origin, facing, width, height);
  }

  private static Optional<Opening> detect(
      final TestContext context, final BlockPos relativeClick, final Direction facing) {
    final OpeningSpace space = new WorldOpeningSpace(context.getWorld());
    return DETECTOR.detect(space, context.getAbsolutePos(relativeClick), facing);
  }

  private static void assertOpening(
      final TestContext context,
      final Optional<Opening> detected,
      final BlockPos relativeOrigin,
      final Direction facing,
      final int width,
      final int height) {
    final Opening expected =
        new Opening(context.getAbsolutePos(relativeOrigin), facing, width, height);

    context.assertTrue(
        detected.equals(Optional.of(expected)),
        "Expected " + expected + " but detected " + detected);
  }

  private static BlockPos buildWall(
      final TestContext context, final Direction facing, final int width, final int height) {
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    for (int across = -WALL_REACH; across <= WALL_REACH; across++) {
      for (int row = 0; row < WALL_HEIGHT; row++) {
        context.setBlockState(
            WALL_CENTRE.offset(widthDirection, across).up(row), (Block) Blocks.STONE);
      }
    }

    final BlockPos origin = WALL_CENTRE.offset(widthDirection, -((width - 1) / 2));
    carve(context, origin, facing, width, height);
    return origin;
  }

  private static void carve(
      final TestContext context,
      final BlockPos origin,
      final Direction facing,
      final int width,
      final int height) {
    final Opening area = new Opening(origin, facing, width, height);
    for (final BlockPos pos : area.positions()) {
      context.setBlockState(pos, Blocks.AIR);
    }
  }
}
