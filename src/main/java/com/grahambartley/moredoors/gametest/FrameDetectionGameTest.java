package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.frame.DoorOrientation;
import com.grahambartley.moredoors.frame.FrameDetection;
import com.grahambartley.moredoors.frame.FrameDetector;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.frame.OpeningSpace;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.frame.WorldOpeningSpace;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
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

  private static final BlockPos WALL_CENTRE = new BlockPos(4, 1, 4);
  private static final int WALL_REACH = 4;
  private static final int WALL_HEIGHT = 6;

  @CustomTestProvider
  public Collection<TestFunction> detectsEverySupportedSize() {
    final List<TestFunction> tests = new ArrayList<>();
    for (int width = MultiBlockConfig.DEFAULT.minDoorWidth();
        width <= MultiBlockConfig.DEFAULT.maxDoorWidth();
        width++) {
      for (int height = MultiBlockConfig.DEFAULT.minDoorHeight();
          height <= MultiBlockConfig.DEFAULT.maxDoorHeight();
          height++) {
        tests.add(sizeTest(width, height));
      }
    }
    return tests;
  }

  @CustomTestProvider
  public Collection<TestFunction> detectsFromEveryApproachAngle() {
    return Stream.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)
        .map(
            facing ->
                test(
                    "detectsfacing." + facing.asString(),
                    context -> assertDetects(context, facing, 3, 3)))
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
  public void aTallDoorwayIsNotLostToAShallowAlcoveBesideIt(TestContext context) {
    final Direction facing = Direction.NORTH;
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos origin = buildWall(context, facing, 1, 5);
    carve(context, origin.offset(widthDirection), facing, 1, 2);

    assertOpening(context, detect(context, origin, facing), origin, facing, 1, 5);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aGapTooShortToWalkThroughIsNotADoorway(TestContext context) {
    final BlockPos origin = buildWall(context, Direction.NORTH, 3, 1);

    context.assertTrue(
        detect(context, origin, Direction.NORTH)
            .equals(new FrameDetection.Refused(RefusalReason.OPENING_TOO_SMALL)),
        "A one block high gap should be refused as too small");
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
  public void waterInTheDoorwayDoesNotBoundTheOpening(TestContext context) {
    final Direction facing = Direction.NORTH;
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos origin = buildWall(context, facing, 3, 3);
    context.setBlockState(origin.offset(widthDirection), Blocks.WATER);

    assertOpening(context, detect(context, origin, facing), origin, facing, 3, 3);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRecessDoesNotStealTheDoorwaysHeight(TestContext context) {
    final Direction facing = Direction.NORTH;
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos doorway = buildWall(context, facing, 4, 3);
    carve(context, doorway.offset(widthDirection, -2), facing, 2, 2);

    assertOpening(context, detect(context, doorway, facing), doorway, facing, 4, 3);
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
    DoorTestSupport.placeDoor(context, (DoorBlock) Blocks.OAK_DOOR, origin);

    final BlockPos beside = origin.offset(widthDirection);
    assertOpening(context, detect(context, beside, facing), beside, facing, 2, 3);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOpeningTallerThanAnyDoorIsFoundFromItsFloor(TestContext context) {
    final Direction facing = Direction.NORTH;
    final BlockPos origin = buildWall(context, facing, 1, WALL_HEIGHT);

    assertOpening(
        context,
        detect(context, origin.up(1), facing),
        origin,
        facing,
        1,
        MultiBlockConfig.DEFAULT.maxDoorHeight());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOpeningBelowTheConfiguredMinimumIsRefused(TestContext context) {
    final Direction facing = Direction.NORTH;
    final BlockPos origin = buildWall(context, facing, 3, 3);

    final FrameDetection detection = detectWith(context, origin, facing, bounds(4, 5, 1, 5));

    context.assertTrue(
        detection.equals(new FrameDetection.Refused(RefusalReason.OPENING_TOO_SMALL)),
        "A three tall doorway should be refused when four is the minimum, got " + detection);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void spaceWiderThanTheMaximumIsCentredOnTheClick(TestContext context) {
    final Direction facing = Direction.NORTH;
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos wide = buildWall(context, facing, 9, 5);
    final BlockPos clicked = wide.offset(widthDirection, 4);

    assertOpening(
        context,
        detect(context, clicked, facing),
        clicked.offset(widthDirection, -2),
        facing,
        MultiBlockConfig.DEFAULT.maxDoorWidth(),
        MultiBlockConfig.DEFAULT.maxDoorHeight());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aMinimumConfiguredAboveTheMaximumStillPlacesADoor(TestContext context) {
    final Direction facing = Direction.NORTH;
    final BlockPos origin = buildWall(context, facing, 5, 5);

    final FrameDetection detection = detectWith(context, origin, facing, bounds(5, 3, 5, 2));

    context.assertTrue(
        detection instanceof FrameDetection.Detected,
        "An impossible pair of bounds should still place a door, got " + detection);
    final Opening opening = ((FrameDetection.Detected) detection).opening();
    context.assertTrue(
        opening.width() == 2 && opening.height() == 3,
        "The bounds should settle on the maximum, got " + opening);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void raisingTheMinimumChangesTheAnswerWithoutARestart(TestContext context) {
    final Direction facing = Direction.NORTH;
    final BlockPos origin = buildWall(context, facing, 1, 2);

    context.assertTrue(
        detect(context, origin, facing) instanceof FrameDetection.Detected,
        "A vanilla sized doorway should place under the default bounds");
    context.assertTrue(
        detectWith(context, origin, facing, bounds(3, 5, 1, 5))
            .equals(new FrameDetection.Refused(RefusalReason.OPENING_TOO_SMALL)),
        "The same doorway should be refused once the minimum is raised");
    context.complete();
  }

  private static TestFunction sizeTest(final int width, final int height) {
    return test(
        "detectssize." + width + "x" + height,
        context -> assertDetects(context, Direction.NORTH, width, height));
  }

  private static TestFunction test(final String name, final Consumer<TestContext> body) {
    return new TestFunction(
        BATCH,
        "framedetectiongametest." + name,
        TEMPLATE,
        TICK_LIMIT,
        0L,
        true,
        context -> {
          body.accept(context);
          context.complete();
        });
  }

  private static void assertDetects(
      final TestContext context, final Direction facing, final int width, final int height) {
    final BlockPos origin = buildWall(context, facing, width, height);

    assertOpening(context, detect(context, origin, facing), origin, facing, width, height);
  }

  private static MultiBlockConfig bounds(
      final int minHeight, final int maxHeight, final int minWidth, final int maxWidth) {
    return new MultiBlockConfig(minHeight, maxHeight, minWidth, maxWidth, true);
  }

  private static FrameDetection detect(
      final TestContext context, final BlockPos relativeClick, final Direction facing) {
    return detectWith(context, relativeClick, facing, MultiBlockConfig.DEFAULT);
  }

  private static FrameDetection detectWith(
      final TestContext context,
      final BlockPos relativeClick,
      final Direction facing,
      final MultiBlockConfig limits) {
    final OpeningSpace space = new WorldOpeningSpace(context.getWorld());
    return FrameDetector.detect(space, context.getAbsolutePos(relativeClick), facing, limits);
  }

  private static void assertOpening(
      final TestContext context,
      final FrameDetection detected,
      final BlockPos relativeOrigin,
      final Direction facing,
      final int width,
      final int height) {
    final Opening expected =
        new Opening(context.getAbsolutePos(relativeOrigin), facing, width, height);

    context.assertTrue(
        detected.equals(new FrameDetection.Detected(expected)),
        "Expected " + expected + " but detected " + detected);
  }

  private static BlockPos buildWall(
      final TestContext context, final Direction facing, final int width, final int height) {
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    for (int across = -WALL_REACH; across <= WALL_REACH; across++) {
      final BlockPos column = WALL_CENTRE.offset(widthDirection, across);
      context.setBlockState(column.down(), Blocks.STONE);
      for (int row = 0; row < WALL_HEIGHT; row++) {
        context.setBlockState(column.up(row), Blocks.STONE);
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
    for (final BlockPos pos : new Opening(origin, facing, width, height).positions()) {
      context.setBlockState(pos, Blocks.AIR);
    }
  }
}
