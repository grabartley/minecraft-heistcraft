package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import com.grahambartley.heistcraft.block.SaloonHinge;
import com.grahambartley.heistcraft.block.SaloonSwing;
import com.grahambartley.heistcraft.block.entity.SaloonDoorBlockEntity;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class SaloonDoorGameTest implements FabricGameTest {

  private static final String STYLE = "saloon_door";
  private static final String TEMPLATE = "heistcraft:door_pad";
  private static final String BATCH = "saloon-doors";
  private static final int TICK_LIMIT = 20;
  private static final int REST_TICK_LIMIT = SaloonDoorBlock.RETURN_TO_REST_TICKS + 40;
  private static final int RESWING_TICK_LIMIT = SaloonDoorBlock.RETURN_TO_REST_TICKS * 3;
  private static final BlockPos LOWER_HALF = new BlockPos(2, 1, 2);
  private static final Direction FACING = Direction.NORTH;
  private static final double A_BLOCK_AWAY = 1.5;
  private static final float SWUNG_DEGREES = 45.0f;
  private static final float CLOSE = 0.01f;
  private static final long SWUNG_TICK = 10L;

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

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = RESWING_TICK_LIMIT)
  public void pushingALeafAgainGivesItAFullRestWindow(final TestContext context) {
    placeLeaf(context);
    pushFrom(context, FACING);
    pushFrom(context, FACING);

    context.runAtTick(
        SaloonDoorBlock.RETURN_TO_REST_TICKS - 10L,
        () -> {
          pushFrom(context, FACING.getOpposite());
          context.assertTrue(
              swingAt(context, LOWER_HALF).isOpen(), "the third push should have swung the leaf");
        });
    context.runAtTick(
        SaloonDoorBlock.RETURN_TO_REST_TICKS + 5L,
        () ->
            context.assertTrue(
                swingAt(context, LOWER_HALF).isOpen(),
                "a leaf pushed again should get a full rest window, not the first push's"));
    context.runAtTick(
        SaloonDoorBlock.RETURN_TO_REST_TICKS * 2L + 10L,
        () -> {
          context.assertTrue(
              swingAt(context, LOWER_HALF) == SaloonSwing.RESTING,
              "the leaf should still come back to rest once its window passes");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = REST_TICK_LIMIT)
  public void aPoweredLeafStaysSwungUntilTheSignalDrops(final TestContext context) {
    placeLeaf(context);
    context.setBlockState(LOWER_HALF.north(), Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        2L,
        () ->
            context.assertTrue(
                swingAt(context, LOWER_HALF).isOpen(), "redstone should swing a saloon leaf"));
    context.runAtTick(
        SaloonDoorBlock.RETURN_TO_REST_TICKS + 10L,
        () -> {
          context.assertTrue(
              swingAt(context, LOWER_HALF).isOpen(),
              "a powered leaf should stay swung rather than resting on its timer");
          context.assertTrue(
              swingAt(context, LOWER_HALF.up()).isOpen(),
              "both halves of a powered leaf should stay swung");
          context.setBlockState(LOWER_HALF.north(), Blocks.AIR);
        });
    context.runAtTick(
        SaloonDoorBlock.RETURN_TO_REST_TICKS + 15L,
        () -> {
          context.assertTrue(
              swingAt(context, LOWER_HALF) == SaloonSwing.RESTING,
              "a leaf should rest as soon as its redstone signal drops");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aVillagerOpeningTheLeafSwingsItRatherThanDesyncingIt(final TestContext context) {
    placeLeaf(context);
    final BlockState placed = context.getBlockState(LOWER_HALF);

    ((SaloonDoorBlock) placed.getBlock())
        .setOpen(null, context.getWorld(), placed, context.getAbsolutePos(LOWER_HALF), true);

    context.assertTrue(
        swingAt(context, LOWER_HALF).isOpen(),
        "anything opening the door through the vanilla path should swing the leaf");
    context.assertTrue(
        DoorTestSupport.isOpen(context, LOWER_HALF),
        "a swung leaf should read as open to vanilla pathfinding");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aMinedLeafReturnsExactlyOneItem(final TestContext context) {
    placeLeaf(context);

    context.getWorld().breakBlock(context.getAbsolutePos(LOWER_HALF), true);

    context.runAtTick(
        2L,
        () -> {
          final int dropped =
              context
                  .getWorld()
                  .getEntitiesByClass(
                      ItemEntity.class,
                      new Box(context.getAbsolutePos(LOWER_HALF)).expand(4.0),
                      item -> item.getStack().isOf(DoorTestSupport.doorNamed(STYLE).asItem()))
                  .stream()
                  .mapToInt(item -> item.getStack().getCount())
                  .sum();

          context.assertTrue(
              dropped == 1, "a mined saloon door should return one item, got " + dropped);
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = REST_TICK_LIMIT)
  public void aLeafPlacedIntoALiveSignalIsSwungRatherThanSecretlyOpen(final TestContext context) {
    context.setBlockState(LOWER_HALF.down(), Blocks.STONE);
    context.setBlockState(LOWER_HALF.north(), Blocks.REDSTONE_BLOCK);

    DoorTestSupport.placeDoorItem(
        context,
        new ItemStack(DoorTestSupport.doorNamed(STYLE).asItem()),
        context.getAbsolutePos(LOWER_HALF),
        FACING);

    context.assertTrue(
        swingAt(context, LOWER_HALF).isOpen(),
        "a leaf placed into a live signal should be swung, not resting while reading as open");
    context.assertTrue(
        swingAt(context, LOWER_HALF) == swingAt(context, LOWER_HALF.up()),
        "both halves of a leaf placed into a live signal should agree");
    context.assertTrue(
        DoorTestSupport.isOpen(context, LOWER_HALF),
        "a swung leaf should read as open to everything that keys off the vanilla property");

    context.runAtTick(
        2L,
        () -> {
          context.setBlockState(LOWER_HALF.north(), Blocks.AIR);
        });
    context.runAtTick(
        8L,
        () -> {
          context.assertTrue(
              swingAt(context, LOWER_HALF) == SaloonSwing.RESTING,
              "a leaf should rest once the signal it was placed into drops");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLeafPushedFromTheFacingSideIsDrawnSwungBack(final TestContext context) {
    assertDrawnSwung(context, FACING, -1);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLeafPushedFromBehindIsDrawnSwungForward(final TestContext context) {
    assertDrawnSwung(context, FACING.getOpposite(), 1);
  }

  private static void assertDrawnSwung(
      final TestContext context, final Direction side, final int way) {
    placeLeaf(context);
    pushFrom(context, side);

    context.runAtTick(
        SWUNG_TICK,
        () -> {
          final BlockPos lower = context.getAbsolutePos(LOWER_HALF);
          final float expected =
              way
                  * SWUNG_DEGREES
                  * SaloonHinge.forwardSign(context.getBlockState(LOWER_HALF).get(DoorBlock.HINGE));
          context.assertTrue(
              context.getWorld().getBlockEntity(lower) instanceof SaloonDoorBlockEntity entity
                  && Math.abs(entity.degreesAt(context.getWorld().getTime()) - expected) < CLOSE,
              "a swung leaf should be drawn turned "
                  + expected
                  + " degrees, the way it swung, once its clip has played");
          context.complete();
        });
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
