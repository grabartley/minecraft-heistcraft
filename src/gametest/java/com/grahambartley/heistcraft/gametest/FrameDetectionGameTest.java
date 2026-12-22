package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.config.MultiBlockConfig;
import com.grahambartley.heistcraft.frame.DoorOrientation;
import com.grahambartley.heistcraft.frame.FrameDetection;
import com.grahambartley.heistcraft.frame.FrameDetector;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.frame.OpeningSpace;
import com.grahambartley.heistcraft.frame.WorldOpeningSpace;
import java.util.Collection;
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

  private static final String TEMPLATE = "heistcraft:frame_pad";
  private static final String BATCH = "frame-detection";
  private static final int TICK_LIMIT = 20;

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
  public void plantsInTheDoorwayDoNotBoundTheOpening(TestContext context) {
    final Direction facing = Direction.NORTH;
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos origin = DoorTestSupport.buildWall(context, facing, 3, 3);
    context.setBlockState(origin, Blocks.SHORT_GRASS);
    context.setBlockState(origin.offset(widthDirection, 2), Blocks.SNOW);

    assertOpening(context, detect(context, origin, facing), origin, facing, 3, 3);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void waterInTheDoorwayDoesNotBoundTheOpening(TestContext context) {
    final Direction facing = Direction.NORTH;
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos origin = DoorTestSupport.buildWall(context, facing, 3, 3);
    context.setBlockState(origin.offset(widthDirection), Blocks.WATER);

    assertOpening(context, detect(context, origin, facing), origin, facing, 3, 3);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBlockStandingInTheDoorwayBoundsTheOpening(TestContext context) {
    final Direction facing = Direction.NORTH;
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos origin = DoorTestSupport.buildWall(context, facing, 3, 3);
    context.setBlockState(origin.offset(widthDirection, 2), Blocks.GLASS);

    assertOpening(context, detect(context, origin, facing), origin, facing, 2, 3);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorAlreadyStandingInTheOpeningBoundsIt(TestContext context) {
    final Direction facing = Direction.NORTH;
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos origin = DoorTestSupport.buildWall(context, facing, 3, 3);
    DoorTestSupport.placeDoor(context, (DoorBlock) Blocks.OAK_DOOR, origin);

    final BlockPos beside = origin.offset(widthDirection);
    assertOpening(context, detect(context, beside, facing), beside, facing, 2, 3);
    context.complete();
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
    final BlockPos origin = DoorTestSupport.buildWall(context, facing, width, height);

    assertOpening(context, detect(context, origin, facing), origin, facing, width, height);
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
}
