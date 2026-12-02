package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.animation.DoorTravelTime;
import com.grahambartley.heistcraft.animation.MotionClips;
import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.block.SlidingDoorBlock;
import com.grahambartley.heistcraft.config.MultiBlockConfig;
import com.grahambartley.heistcraft.door.DoorInteractionContext;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.frame.DoorOrientation;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import com.grahambartley.heistcraft.structure.AnimatedLeafToggle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class DoorTestSupport {

  public static final BlockPos WALL_CENTRE = new BlockPos(4, 1, 4);
  public static final int WALL_REACH = 4;
  public static final int WALL_HEIGHT = 6;
  public static final int FLOOR_REACH = 4;

  private DoorTestSupport() {}

  public static BlockPos buildWall(
      final TestContext context, final Direction facing, final int width, final int height) {
    buildSolidWall(context, facing);
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos origin = WALL_CENTRE.offset(widthDirection, -((width - 1) / 2));
    carve(context, origin, facing, width, height);
    return origin;
  }

  public static void buildSolidWall(final TestContext context, final Direction facing) {
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    for (int across = -WALL_REACH; across <= WALL_REACH; across++) {
      final BlockPos column = WALL_CENTRE.offset(widthDirection, across);
      for (int depth = -FLOOR_REACH; depth <= FLOOR_REACH; depth++) {
        context.setBlockState(column.offset(facing, depth).down(), Blocks.STONE);
      }
      for (int row = 0; row < WALL_HEIGHT; row++) {
        context.setBlockState(column.up(row), Blocks.STONE);
      }
    }
  }

  public static void carve(
      final TestContext context,
      final BlockPos origin,
      final Direction facing,
      final int width,
      final int height) {
    for (final BlockPos pos : new Opening(origin, facing, width, height).positions()) {
      context.setBlockState(pos, Blocks.AIR);
    }
  }

  public static void placeDoor(
      final TestContext context, final DoorBlock door, final BlockPos lowerPos) {
    final BlockState lower =
        door.getDefaultState()
            .with(DoorBlock.FACING, Direction.NORTH)
            .with(DoorBlock.HALF, DoubleBlockHalf.LOWER);

    context.setBlockState(lowerPos, lower);
    context.setBlockState(lowerPos.up(), lower.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
  }

  public static BlockPos relative(final TestContext context, final BlockPos absolutePos) {
    return absolutePos.subtract(context.getAbsolutePos(BlockPos.ORIGIN));
  }

  public static boolean isOpen(final TestContext context, final BlockPos pos) {
    return context.getBlockState(pos).get(DoorBlock.OPEN);
  }

  public static PlayerEntity survivalPlayer(final TestContext context) {
    return context.createMockPlayer(GameMode.SURVIVAL);
  }

  public static BlockHitResult hitOn(final TestContext context, final BlockPos relativePos) {
    final BlockPos absolutePos = context.getAbsolutePos(relativePos);
    return new BlockHitResult(Vec3d.ofCenter(absolutePos), Direction.NORTH, absolutePos, false);
  }

  public static String english(final String translationKey) {
    return Text.translatable(translationKey).getString();
  }

  public static int settledAfterLongestSwing(final Block block) {
    return DoorTravelTime.ticks(
            MotionClips.of(block),
            MultiBlockConfig.DEFAULT_MAX_DOOR_WIDTH,
            MultiBlockConfig.DEFAULT_MAX_DOOR_HEIGHT)
        + AnimatedLeafToggle.STEP_TICKS
        + 2;
  }

  public static DoorBlock doorNamed(final String style) {
    return ModDoors.doors().stream()
        .filter(door -> door.name().equals(style))
        .findFirst()
        .map(RegisteredDoor::block)
        .orElseThrow(() -> new IllegalStateException(style + " is not registered"));
  }

  public static BaseDoorBlock multiBlockDoorNamed(final String style) {
    final DoorBlock door = doorNamed(style);
    if (door instanceof BaseDoorBlock multiBlock) {
      return multiBlock;
    }
    throw new IllegalStateException(style + " is not a multi-block door");
  }

  public static ActionResult placeDoorItem(
      final TestContext context,
      final ItemStack stack,
      final BlockPos absolutePos,
      final Direction facing) {
    final PlayerEntity player = survivalPlayer(context);
    player.setYaw(facing.asRotation());
    player.setStackInHand(Hand.MAIN_HAND, stack);
    final BlockHitResult hit =
        new BlockHitResult(Vec3d.ofCenter(absolutePos), Direction.UP, absolutePos, false);
    return ((BlockItem) stack.getItem())
        .place(new ItemPlacementContext(context.getWorld(), player, Hand.MAIN_HAND, stack, hit));
  }

  public static ActionResult interact(
      final TestContext context,
      final DoorInteractionPipeline pipeline,
      final BlockPos absolutePos,
      final Direction facing) {
    return pipeline.resolve(
        new DoorInteractionContext(
            context.getWorld(),
            absolutePos,
            context.getWorld().getBlockState(absolutePos),
            survivalPlayer(context),
            new BlockHitResult(Vec3d.ofCenter(absolutePos), facing, absolutePos, false)));
  }

  public static int coverAt(final TestContext context, final BlockPos absolutePos) {
    return context.getWorld().getBlockState(absolutePos).get(SlidingDoorBlock.COVER);
  }

  public static boolean isOpenAt(final TestContext context, final BlockPos absolutePos) {
    return context.getWorld().getBlockState(absolutePos).get(DoorBlock.OPEN);
  }

  public static List<TestFunction> everySizeUpTo(
      final String batch,
      final String template,
      final int tickLimit,
      final List<String> styles,
      final int maxWidth,
      final List<Integer> heights,
      final SizedDoorCheck check) {
    final List<TestFunction> tests = new ArrayList<>();
    for (final String style : styles) {
      for (int width = 1; width <= maxWidth; width++) {
        for (final int height : heights) {
          final int placedWidth = width;
          tests.add(
              new TestFunction(
                  batch,
                  batch + ".placesatsize." + style + "." + width + "x" + height,
                  template,
                  tickLimit,
                  0L,
                  true,
                  context -> check.run(context, style, placedWidth, height)));
        }
      }
    }
    return tests;
  }

  @FunctionalInterface
  public interface SizedDoorCheck {
    void run(TestContext context, String style, int width, int height);
  }
}
