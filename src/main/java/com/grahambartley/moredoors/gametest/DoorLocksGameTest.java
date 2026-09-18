package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class DoorLocksGameTest implements FabricGameTest {

  private static final String BATCH = "door-locks";

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aLockFittedToADoorIsFoundFromEitherHalf(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final DoorLock lock = LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);
    final BlockPos lower = context.getAbsolutePos(LockTestSupport.LOWER_HALF);

    context.assertTrue(
        DoorLocks.at(context.getWorld(), lower).equals(Optional.of(lock)),
        "The lower half should report its lock");
    context.assertTrue(
        DoorLocks.at(context.getWorld(), lower.up()).equals(Optional.of(lock)),
        "The upper half should report the same lock");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aDoorWithNoLockReportsNone(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);

    context.assertTrue(
        DoorLocks.at(context.getWorld(), context.getAbsolutePos(LockTestSupport.LOWER_HALF))
            .isEmpty(),
        "An unfitted door should report no lock");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void takingALockLeavesTheDoorCarryingNothing(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final DoorLock lock = LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, false);
    final BlockPos anchor = context.getAbsolutePos(LockTestSupport.LOWER_HALF);

    context.assertTrue(
        DoorLocks.take(context.getWorld(), anchor).equals(Optional.of(lock)),
        "Taking the lock should hand it back");
    context.assertTrue(
        DoorLocks.at(context.getWorld(), anchor).isEmpty(),
        "The door should carry nothing afterwards");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aVanillaDoorStaysAVanillaBlockOnceLocked(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    context.expectBlock(Blocks.OAK_DOOR, LockTestSupport.LOWER_HALF);
    context.assertTrue(
        context.getWorld().getBlockEntity(context.getAbsolutePos(LockTestSupport.LOWER_HALF))
            == null,
        "Fitting a lock should not give a vanilla door a block entity");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.FRAME_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aMultiBlockDoorKeepsItsLockAcrossAnOpenAndCloseCycle(TestContext context) {
    final ServerWorld world = context.getWorld();
    final DoorStructure structure = LockTestSupport.wideDoor(context);
    final DoorLock lock = new DoorLock(LockTestSupport.FIRST, LockMetal.GOLD, false);
    DoorLocks.put(world, structure.origin(), lock);

    DoorStructureToggle.setOpen(world, structure, true, null);
    context.assertTrue(
        DoorLocks.at(world, structure.origin()).equals(Optional.of(lock)),
        "Opening a wide door should not shake its lock off");

    DoorStructureToggle.setOpen(world, structure, false, null);
    context.assertTrue(
        DoorLocks.at(world, structure.origin()).equals(Optional.of(lock)),
        "Closing a wide door should not shake its lock off");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.FRAME_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aMultiBlockDoorCarriesExactlyOneLockHoweverManyPartsItHas(TestContext context) {
    final DoorStructure structure = LockTestSupport.wideDoor(context);
    DoorLocks.put(
        context.getWorld(),
        structure.origin(),
        new DoorLock(LockTestSupport.FIRST, LockMetal.GOLD, true));

    long fitted =
        structure.positions().stream()
            .filter(pos -> DoorLocks.store(context.getWorld()).has(pos))
            .count();
    context.assertTrue(fitted == 1, "A wide door should hold one lock entry, not " + fitted);
    context.complete();
  }
}
