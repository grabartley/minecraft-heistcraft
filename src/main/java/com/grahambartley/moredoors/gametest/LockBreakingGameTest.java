package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockIdentity;
import com.grahambartley.moredoors.lock.LockItem;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;

public final class LockBreakingGameTest implements FabricGameTest {

  private static final String TEMPLATE = "more-doors:door_pad";
  private static final String FRAME_TEMPLATE = "more-doors:frame_pad";
  private static final String BATCH = "lock-breaking";
  private static final int TICK_LIMIT = 40;
  private static final BlockPos LOWER_HALF = new BlockPos(2, 1, 2);
  private static final double DROP_REACH = 4.0;

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingALockedDoorHandsTheLockBack(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    final DoorLock lock = LockTestSupport.fit(context, LOWER_HALF, true);

    breakDoor(context, DoorTestSupport.survivalPlayer(context));

    context.assertTrue(
        droppedLockIds(context).equals(List.of(lock.id())),
        "Breaking a locked door should drop exactly its lock, got " + droppedLockIds(context));
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRecoveredLockKeepsTheIdItsKeysWereCutFor(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    final DoorLock lock = LockTestSupport.fit(context, LOWER_HALF, false);

    breakDoor(context, DoorTestSupport.survivalPlayer(context));

    context.assertTrue(
        droppedLockIds(context).contains(lock.id()),
        "A recovered lock must keep its id so its old keys still work");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingALockedDoorLeavesNoAttachmentBehind(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    LockTestSupport.fit(context, LOWER_HALF, true);

    breakDoor(context, DoorTestSupport.survivalPlayer(context));

    context.assertTrue(
        !DoorLocks.store(context.getWorld()).has(context.getAbsolutePos(LOWER_HALF)),
        "No lock entry should outlive the door it was fitted to");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingALockedDoorInCreativeDropsNothing(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    LockTestSupport.fit(context, LOWER_HALF, true);

    breakDoor(context, context.createMockPlayer(GameMode.CREATIVE));

    context.assertTrue(
        droppedLockIds(context).isEmpty(),
        "Creative breaking should drop nothing, exactly as vanilla does");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void withDroppingOffBreakingALockedDoorDestroysItsLock(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    LockTestSupport.fit(context, LOWER_HALF, true);

    LockTestSupport.withLockConfig(
        locks -> locks.withDropLockOnBreak(false),
        () -> {
          breakDoor(context, DoorTestSupport.survivalPlayer(context));
          context.assertTrue(
              droppedLockIds(context).isEmpty(),
              "With dropping off, a locked door should destroy its lock");
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void withDroppingOffAnUnlockedLockStillComesBack(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LOWER_HALF);
    final DoorLock lock = LockTestSupport.fit(context, LOWER_HALF, false);

    LockTestSupport.withLockConfig(
        locks -> locks.withDropLockOnBreak(false),
        () -> {
          breakDoor(context, DoorTestSupport.survivalPlayer(context));
          context.assertTrue(
              droppedLockIds(context).contains(lock.id()),
              "Destroying the lock is the price of breaking a door that was locked, not one left open");
        });
    context.complete();
  }

  @GameTest(templateName = FRAME_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingAMultiBlockDoorDropsExactlyOneLock(TestContext context) {
    final DoorStructure structure = wideDoor(context);
    DoorLocks.put(
        context.getWorld(),
        structure.origin(),
        new DoorLock(LockTestSupport.FIRST, LockMetal.GOLD, true));

    final BlockPos struck = structure.posAt(2, 2);
    breakAt(context, struck, DoorTestSupport.survivalPlayer(context));

    context.assertTrue(
        droppedLockIdsNear(context, structure.origin()).size() == 1,
        "A wide door should give back one lock, not one per block");
    context.complete();
  }

  private static void breakDoor(final TestContext context, final PlayerEntity player) {
    breakAt(context, context.getAbsolutePos(LOWER_HALF), player);
  }

  private static void breakAt(
      final TestContext context, final BlockPos pos, final PlayerEntity player) {
    final ServerWorld world = context.getWorld();
    PlayerBlockBreakEvents.BEFORE
        .invoker()
        .beforeBlockBreak(world, player, pos, world.getBlockState(pos), world.getBlockEntity(pos));
    world.breakBlock(pos, !player.isCreative(), player);
  }

  private static List<UUID> droppedLockIds(final TestContext context) {
    return droppedLockIdsNear(context, context.getAbsolutePos(LOWER_HALF));
  }

  private static List<UUID> droppedLockIdsNear(final TestContext context, final BlockPos pos) {
    return context
        .getWorld()
        .getEntitiesByClass(
            ItemEntity.class, Box.from(pos.toCenterPos()).expand(DROP_REACH), item -> true)
        .stream()
        .map(ItemEntity::getStack)
        .filter(stack -> stack.getItem() instanceof LockItem)
        .map(LockIdentity::of)
        .flatMap(java.util.Optional::stream)
        .toList();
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
