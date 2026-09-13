package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.SaloonDoorBlock;
import com.grahambartley.moredoors.block.SaloonSwing;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class SaloonDoorGameTest implements FabricGameTest {

  private static final String STYLE = "saloon_door";
  private static final String TEMPLATE = "more-doors:door_pad";
  private static final String BATCH = "saloon-doors";
  private static final int TICK_LIMIT = 20;
  private static final int REST_TICK_LIMIT = SaloonDoorBlock.RETURN_TO_REST_TICKS + 40;
  private static final BlockPos LOWER_HALF = new BlockPos(2, 1, 2);
  private static final Direction FACING = Direction.NORTH;
  private static final double A_BLOCK_AWAY = 1.5;

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLeafPushedFromTheFacingSideSwingsAwayFromThePusher(final TestContext context) {
    placeLeaf(context);

    pushFrom(context, FACING);

    context.assertTrue(
        swingAt(context, LOWER_HALF) == SaloonSwing.BACK,
        "a leaf pushed from the side it faces should swing away, not into the pusher");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLeafPushedFromBehindSwingsTheOtherWay(final TestContext context) {
    placeLeaf(context);

    pushFrom(context, FACING.getOpposite());

    context.assertTrue(
        swingAt(context, LOWER_HALF) == SaloonSwing.FORWARD,
        "a leaf pushed from behind should swing forward, so it opens both ways");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void bothHalvesOfALeafSwingTogether(final TestContext context) {
    placeLeaf(context);

    pushFrom(context, FACING);

    context.assertTrue(
        swingAt(context, LOWER_HALF) == swingAt(context, LOWER_HALF.up()),
        "a saloon door should swing as one leaf rather than splitting at the waist");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = REST_TICK_LIMIT)
  public void aSwungLeafReturnsToRestOnItsOwn(final TestContext context) {
    placeLeaf(context);
    pushFrom(context, FACING);
    context.assertTrue(swingAt(context, LOWER_HALF).isOpen(), "the leaf should have swung at all");

    context.runAtTick(
        SaloonDoorBlock.RETURN_TO_REST_TICKS + 20L,
        () -> {
          context.assertTrue(
              swingAt(context, LOWER_HALF) == SaloonSwing.RESTING,
              "a saloon leaf should come back to rest rather than standing open");
          context.assertTrue(
              !DoorTestSupport.isOpen(context, LOWER_HALF),
              "a leaf back at rest should read as a closed door to everything else");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void pushingASwungLeafSettlesItBackToRestImmediately(final TestContext context) {
    placeLeaf(context);
    pushFrom(context, FACING);

    pushFrom(context, FACING);

    context.assertTrue(
        swingAt(context, LOWER_HALF) == SaloonSwing.RESTING,
        "pushing an already swung leaf should settle it rather than swing it further");
    context.complete();
  }

  private static void placeLeaf(final TestContext context) {
    DoorTestSupport.placeDoor(context, DoorTestSupport.doorNamed(STYLE), LOWER_HALF);
    context.assertTrue(
        context.getBlockState(LOWER_HALF).get(DoorBlock.HALF) == DoubleBlockHalf.LOWER,
        STYLE + " should have placed its lower half");
  }

  private static void pushFrom(final TestContext context, final Direction side) {
    final PlayerEntity pusher = context.createMockPlayer(GameMode.SURVIVAL);
    final Vec3d standing =
        Vec3d.ofCenter(context.getAbsolutePos(LOWER_HALF))
            .add(Vec3d.of(side.getVector()).multiply(A_BLOCK_AWAY));
    pusher.refreshPositionAndAngles(standing.getX(), standing.getY(), standing.getZ(), 0.0f, 0.0f);
    context.useBlock(LOWER_HALF, pusher, DoorTestSupport.hitOn(context, LOWER_HALF));
  }

  private static SaloonSwing swingAt(final TestContext context, final BlockPos pos) {
    final BlockState state = context.getBlockState(pos);
    context.assertTrue(state.getBlock() instanceof SaloonDoorBlock, pos + " is not a saloon door");
    return state.get(SaloonDoorBlock.SWING);
  }
}
