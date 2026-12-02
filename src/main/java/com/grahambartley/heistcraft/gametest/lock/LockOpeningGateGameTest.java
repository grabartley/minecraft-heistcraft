package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.door.DoorOperationGates;
import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class LockOpeningGateGameTest implements FabricGameTest {

  private static final String BATCH = "lock-opening-gate";
  private static final BlockPos LEVER_SUPPORT = new BlockPos(1, 1, 2);
  private static final int REDSTONE_SETTLE_TICKS = 10;
  private static final int WIDE_REDSTONE_TICK_LIMIT = 120;
  private static final int WIDE_REDSTONE_SETTLE_TICKS = 40;

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aLockedVanillaDoorRefusesRedstone(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    context.setBlockState(LEVER_SUPPORT, Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        REDSTONE_SETTLE_TICKS,
        () -> {
          context.assertTrue(
              !DoorTestSupport.isOpen(context, LockTestSupport.LOWER_HALF),
              "Redstone must not open a door that is locked");
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void anUnlockedVanillaDoorStillAnswersRedstone(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, false);

    context.setBlockState(LEVER_SUPPORT, Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        REDSTONE_SETTLE_TICKS,
        () -> {
          context.assertTrue(
              DoorTestSupport.isOpen(context, LockTestSupport.LOWER_HALF),
              "A lock left open should not stop redstone working");
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aLockedDoorCanStillBeShut(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final BlockPos absolute = context.getAbsolutePos(LockTestSupport.LOWER_HALF);
    context.setBlockState(
        LockTestSupport.LOWER_HALF,
        context.getBlockState(LockTestSupport.LOWER_HALF).with(DoorBlock.OPEN, true));
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    ((DoorBlock) Blocks.OAK_DOOR)
        .setOpen(
            null,
            context.getWorld(),
            context.getBlockState(LockTestSupport.LOWER_HALF),
            absolute,
            false);

    context.assertTrue(
        !DoorTestSupport.isOpen(context, LockTestSupport.LOWER_HALF),
        "Locking a door should stop it opening, not trap it open");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.FRAME_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aLockedMultiBlockDoorRefusesToOpen(TestContext context) {
    final DoorStructure structure = LockTestSupport.wideDoor(context);
    DoorLocks.put(
        context.getWorld(),
        structure.origin(),
        new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, true));

    context.assertTrue(
        !DoorStructureToggle.setOpen(context.getWorld(), structure, true, null),
        "A locked wide door should refuse to swing");
    context.complete();
  }

  private static void powerFrom(final TestContext context, final DoorStructure structure) {
    context
        .getWorld()
        .setBlockState(
            structure.posAt(structure.width() - 1, 0).offset(structure.facing().getOpposite()),
            Blocks.REDSTONE_BLOCK.getDefaultState(),
            Block.NOTIFY_ALL);
  }

  @GameTest(
      templateName = LockTestSupport.FRAME_TEMPLATE,
      batchId = BATCH,
      tickLimit = WIDE_REDSTONE_TICK_LIMIT)
  public void aLockedMultiBlockDoorRefusesRedstoneThroughItsOwnBlock(TestContext context) {
    final DoorStructure structure = LockTestSupport.wideDoor(context);
    DoorLocks.put(
        context.getWorld(),
        structure.origin(),
        new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, true));

    powerFrom(context, structure);

    context.runAtTick(
        WIDE_REDSTONE_SETTLE_TICKS,
        () -> {
          context.assertTrue(
              !DoorStructureToggle.isOpen(context.getWorld(), structure),
              "Redstone must not open a wide door that is locked");
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.FRAME_TEMPLATE,
      batchId = BATCH,
      tickLimit = WIDE_REDSTONE_TICK_LIMIT)
  public void anUnlockedMultiBlockDoorAnswersRedstoneThroughItsOwnBlock(TestContext context) {
    final DoorStructure structure = LockTestSupport.wideDoor(context);
    DoorLocks.put(
        context.getWorld(),
        structure.origin(),
        new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, false));

    powerFrom(context, structure);

    context.runAtTick(
        WIDE_REDSTONE_SETTLE_TICKS,
        () -> {
          context.assertTrue(
              DoorStructureToggle.isOpen(context.getWorld(), structure),
              "A lock left open should not stop redstone reaching a wide door");
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.FRAME_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void anUnlockedMultiBlockDoorStillOpens(TestContext context) {
    final DoorStructure structure = LockTestSupport.wideDoor(context);
    DoorLocks.put(
        context.getWorld(),
        structure.origin(),
        new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, false));

    context.assertTrue(
        DoorStructureToggle.setOpen(context.getWorld(), structure, true, null),
        "A lock left open should not stop a wide door swinging");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void theLockGateIsInstalledOnTheServer(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    context.assertTrue(
        !DoorOperationGates.shared()
            .allowsOpening(context.getWorld(), context.getAbsolutePos(LockTestSupport.LOWER_HALF)),
        "The lock system should have registered its gate at startup");
    context.complete();
  }
}
