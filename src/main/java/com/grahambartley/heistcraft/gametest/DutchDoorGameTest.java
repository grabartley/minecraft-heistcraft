package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.DutchDoorBlock;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.structure.DutchDoorParts;
import com.grahambartley.heistcraft.structure.DutchDoorState;
import com.grahambartley.heistcraft.structure.DutchDoorToggle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class DutchDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final String BATCH = "dutch-doors";
  private static final int TICK_LIMIT = 40;
  private static final String STYLE = "dutch_door";
  private static final Direction FACING = Direction.NORTH;
  private static final List<Integer> HEIGHTS = List.of(2, 3, 4, 5);

  private static DoorStructure place(final TestContext context, final int width, final int height) {
    final BlockPos origin =
        context.getAbsolutePos(DoorTestSupport.buildWall(context, FACING, width, height));
    final ActionResult placed =
        DoorTestSupport.placeDoorItem(
            context, new ItemStack(DoorTestSupport.doorNamed(STYLE)), origin, FACING);
    context.assertTrue(placed == ActionResult.SUCCESS, "the Dutch door should place");
    return DoorStructures.at(context.getWorld(), origin).orElseThrow();
  }

  private static ActionResult click(
      final TestContext context, final PlayerEntity player, final BlockPos pos) {
    final ServerWorld world = context.getWorld();
    final BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(pos), FACING, pos, false);
    final ActionResult intercepted =
        UseBlockCallback.EVENT.invoker().interact(player, world, Hand.MAIN_HAND, hit);
    if (intercepted != ActionResult.PASS) {
      return intercepted;
    }
    return world.getBlockState(pos).onUse(world, player, hit);
  }

  private static ActionResult click(final TestContext context, final BlockPos pos) {
    return click(context, DoorTestSupport.survivalPlayer(context), pos);
  }

  private static BlockPos upperCell(final DoorStructure door) {
    return door.posAt(0, door.height() - 1);
  }

  private static BlockPos lowerCell(final DoorStructure door) {
    return door.posAt(0, 0);
  }

  private static DutchDoorState stateOf(final TestContext context, final DoorStructure door) {
    return DutchDoorToggle.stateOf(context.getWorld(), door);
  }

  private static void assertArranged(
      final TestContext context, final DoorStructure door, final DutchDoorState expected) {
    final ServerWorld world = context.getWorld();
    context.assertTrue(
        stateOf(context, door) == expected,
        "the door should be " + expected + " but is " + stateOf(context, door));
    for (int column = 0; column < door.width(); column++) {
      for (int row = 0; row < door.height(); row++) {
        final boolean open = expected.opensRow(row, door.height());
        final BlockState cell = world.getBlockState(door.cellPos(column, row, open));
        context.assertTrue(
            cell.getBlock() instanceof DutchDoorBlock && cell.get(DoorBlock.OPEN) == open,
            "column " + column + " row " + row + " should stand " + (open ? "open" : "shut"));
      }
    }
  }

  private TestFunction test(final String name, final Consumer<TestContext> body) {
    return new TestFunction(BATCH, BATCH + "." + name, TEMPLATE, TICK_LIMIT, 0L, true, body);
  }

  @CustomTestProvider
  public Collection<TestFunction> theClickTableHoldsAtEveryHeight() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final int height : HEIGHTS) {
      tests.add(test("clicktable.h" + height, context -> walkTheClickTable(context, height)));
    }
    return tests;
  }

  private static void walkTheClickTable(final TestContext context, final int height) {
    final DoorStructure door = place(context, 1, height);
    assertArranged(context, door, DutchDoorState.CLOSED);

    click(context, upperCell(door));
    assertArranged(context, door, DutchDoorState.UPPER_OPEN);
    click(context, upperCell(door));
    assertArranged(context, door, DutchDoorState.CLOSED);

    click(context, lowerCell(door));
    assertArranged(context, door, DutchDoorState.OPEN);
    click(context, upperCell(door));
    assertArranged(context, door, DutchDoorState.CLOSED);

    click(context, upperCell(door));
    click(context, lowerCell(door));
    assertArranged(context, door, DutchDoorState.OPEN);
    click(context, lowerCell(door));
    assertArranged(context, door, DutchDoorState.CLOSED);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void everyBlockOfAPartOperatesThatPart(final TestContext context) {
    final DoorStructure door = place(context, 2, 5);
    final int firstUpper = DutchDoorParts.firstUpperRow(door.height());

    click(context, door.posAt(1, firstUpper));
    assertArranged(context, door, DutchDoorState.UPPER_OPEN);
    click(context, door.openPosAt(1, firstUpper));
    assertArranged(context, door, DutchDoorState.CLOSED);
    click(context, door.posAt(1, firstUpper - 1));
    assertArranged(context, door, DutchDoorState.OPEN);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void bothLeavesOfAWideDoorOpenTheirUpperPartsTogether(final TestContext context) {
    final DoorStructure door = place(context, 4, 3);
    context.assertTrue(door.isDouble(), "a four wide door should split into two leaves");

    click(context, door.posAt(3, 2));

    assertArranged(context, door, DutchDoorState.UPPER_OPEN);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void redstoneOpensAndClosesBothParts(final TestContext context) {
    final DoorStructure door = place(context, 1, 3);
    final ServerWorld world = context.getWorld();
    click(context, upperCell(door));
    final BlockPos power = door.posAt(0, 0).offset(FACING.getOpposite());

    world.setBlockState(power, Blocks.REDSTONE_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
    context.runAtTick(
        context.getTick() + 5,
        () -> {
          assertArranged(context, door, DutchDoorState.OPEN);
          world.setBlockState(power, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        });
    context.runAtTick(
        context.getTick() + 15,
        () -> {
          assertArranged(context, door, DutchDoorState.CLOSED);
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedDutchDoorKeepsBothPartsShutWhicheverIsClicked(final TestContext context) {
    final DoorStructure door = place(context, 1, 4);
    LockTestSupport.fit(context, DoorTestSupport.relative(context, door.origin()), true);

    final ActionResult upper = click(context, upperCell(door));
    final ActionResult lower = click(context, lowerCell(door));

    context.assertTrue(upper == ActionResult.SUCCESS, "clicking the upper part should rattle");
    context.assertTrue(lower == ActionResult.SUCCESS, "clicking the lower part should rattle");
    assertArranged(context, door, DutchDoorState.CLOSED);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aVillagerOpensTheWholeDoorNeverOnlyTheTop(final TestContext context) {
    final DoorStructure door = place(context, 1, 4);
    final ServerWorld world = context.getWorld();
    final BlockPos upper = upperCell(door);
    final BlockState state = world.getBlockState(upper);

    ((DoorBlock) state.getBlock()).setOpen(null, world, state, upper, true);
    assertArranged(context, door, DutchDoorState.OPEN);

    final BlockState open = world.getBlockState(door.origin());
    ((DoorBlock) open.getBlock()).setOpen(null, world, open, door.origin(), false);
    assertArranged(context, door, DutchDoorState.CLOSED);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoPlayersClickingBothPartsInOneTickLeaveAnAllowedState(final TestContext context) {
    final DoorStructure door = place(context, 2, 4);
    final PlayerEntity first = DoorTestSupport.survivalPlayer(context);
    final PlayerEntity second = DoorTestSupport.survivalPlayer(context);

    click(context, first, upperCell(door));
    click(context, second, lowerCell(door));

    final DutchDoorState settled = stateOf(context, door);
    context.assertTrue(
        Set.of(DutchDoorState.values()).contains(settled), "the door must be in a known state");
    assertArranged(context, door, settled);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theUpperPartNeedsRoomToSwing(final TestContext context) {
    final DoorStructure door = place(context, 3, 2);
    final ServerWorld world = context.getWorld();
    final BlockPos blocker = door.openPosAt(2, 1);
    world.setBlockState(blocker, Blocks.STONE.getDefaultState(), Block.NOTIFY_ALL);

    final ActionResult result = click(context, upperCell(door));

    context.assertTrue(result == ActionResult.FAIL, "a blocked upper part should refuse");
    assertArranged(context, door, DutchDoorState.CLOSED);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingTheUpperPartWhileOpenReturnsOneDoor(final TestContext context) {
    final DoorStructure door = place(context, 2, 4);
    click(context, upperCell(door));
    final BlockPos broken = door.openPosAt(1, 3);
    final ServerWorld world = context.getWorld();

    world
        .getBlockState(broken)
        .getBlock()
        .onBreak(
            world, broken, world.getBlockState(broken), DoorTestSupport.survivalPlayer(context));

    for (final BlockPos pos : door.reservedPositions()) {
      context.assertFalse(
          world.getBlockState(pos).getBlock() instanceof DutchDoorBlock,
          "no part of the door should be left at " + pos);
    }
    context.assertEquals(
        1,
        world
            .getEntitiesByClass(ItemEntity.class, new Box(door.origin()).expand(5), item -> true)
            .size(),
        "exactly one door should drop");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theStructureOpenFlagFollowsTheLowerPart(final TestContext context) {
    final DoorStructure door = place(context, 1, 2);

    click(context, upperCell(door));
    context.assertFalse(
        DoorStructureToggle.isOpen(context.getWorld(), door),
        "open at the top is not open for redstone, locks, or villagers");
    click(context, lowerCell(door));
    context.assertTrue(DoorStructureToggle.isOpen(context.getWorld(), door), "open fully is open");
    context.complete();
  }
}
