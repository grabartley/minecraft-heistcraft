package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.door.DoorOperationGates;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class LockOpeningGateGameTest implements FabricGameTest {

  private static final String TEMPLATE = "more-doors:door_pad";
  private static final String FRAME_TEMPLATE = "more-doors:frame_pad";
  private static final String BATCH = "lock-opening-gate";
  private static final int TICK_LIMIT = 60;
  private static final BlockPos LOWER_HALF = new BlockPos(2, 1, 2);
  private static final BlockPos LEVER_SUPPORT = new BlockPos(1, 1, 2);
  private static final int REDSTONE_SETTLE_TICKS = 10;

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedVanillaDoorRefusesRedstone(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    LockTestSupport.fit(context, LOWER_HALF, true);

    context.setBlockState(LEVER_SUPPORT, Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        REDSTONE_SETTLE_TICKS,
        () -> {
          context.assertTrue(
              !DoorTestSupport.isOpen(context, LOWER_HALF),
              "Redstone must not open a door that is locked");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anUnlockedVanillaDoorStillAnswersRedstone(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    LockTestSupport.fit(context, LOWER_HALF, false);

    context.setBlockState(LEVER_SUPPORT, Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        REDSTONE_SETTLE_TICKS,
        () -> {
          context.assertTrue(
              DoorTestSupport.isOpen(context, LOWER_HALF),
              "A lock left open should not stop redstone working");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedDoorCanStillBeShut(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    final BlockPos absolute = context.getAbsolutePos(LOWER_HALF);
    context.setBlockState(LOWER_HALF, context.getBlockState(LOWER_HALF).with(DoorBlock.OPEN, true));
    LockTestSupport.fit(context, LOWER_HALF, true);

    ((DoorBlock) Blocks.OAK_DOOR)
        .setOpen(null, context.getWorld(), context.getBlockState(LOWER_HALF), absolute, false);

    context.assertTrue(
        !DoorTestSupport.isOpen(context, LOWER_HALF),
        "Locking a door should stop it opening, not trap it open");
    context.complete();
  }

  @GameTest(templateName = FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedMultiBlockDoorRefusesToOpen(TestContext context) {
    final DoorStructure structure = wideDoor(context);
    DoorLocks.put(
        context.getWorld(),
        structure.origin(),
        new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, true));

    context.assertTrue(
        !DoorStructureToggle.setOpen(context.getWorld(), structure, true, null),
        "A locked wide door should refuse to swing");
    context.complete();
  }

  @GameTest(templateName = FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anUnlockedMultiBlockDoorStillOpens(TestContext context) {
    final DoorStructure structure = wideDoor(context);
    DoorLocks.put(
        context.getWorld(),
        structure.origin(),
        new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, false));

    context.assertTrue(
        DoorStructureToggle.setOpen(context.getWorld(), structure, true, null),
        "A lock left open should not stop a wide door swinging");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theLockGateIsInstalledOnTheServer(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    LockTestSupport.fit(context, LOWER_HALF, true);

    context.assertTrue(
        !DoorOperationGates.shared()
            .allowsOpening(context.getWorld(), context.getAbsolutePos(LOWER_HALF)),
        "The lock system should have registered its gate at startup");
    context.complete();
  }

  private static DoorStructure wideDoor(final TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, Direction.NORTH, 3, 3);
    final BaseDoorBlock door = DoorTestSupport.multiBlockDoorNamed("glass_door");
    return DoorStructurePlacer.place(
            context.getWorld(),
            door,
            new Opening(context.getAbsolutePos(origin), Direction.NORTH, 3, 3),
            false)
        .orElseThrow(() -> new IllegalStateException("The wide door should have been placed"));
  }
}
