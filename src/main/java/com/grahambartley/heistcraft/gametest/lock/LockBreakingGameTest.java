package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockItem;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.FacingBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public final class LockBreakingGameTest implements FabricGameTest {

  private static final String BATCH = "lock-breaking";
  private static final double DROP_REACH = 4.0;
  private static final float EXPLOSION_POWER = 4.0f;
  private static final BlockPos POWER = new BlockPos(0, 1, 2);
  private static final BlockPos PISTON = new BlockPos(1, 1, 2);
  private static final BlockPos PUSHED = new BlockPos(2, 1, 2);
  private static final int PISTON_TICK_LIMIT = 80;
  private static final int PISTON_SETTLE_TICK = 30;
  private static final long POWERED_TICKS = 10L;

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void breakingALockedDoorHandsTheLockBack(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final DoorLock lock = LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    breakDoor(context, DoorTestSupport.survivalPlayer(context));

    context.assertTrue(
        droppedLockIds(context).equals(List.of(lock.id())),
        "Breaking a locked door should drop exactly its lock, got " + droppedLockIds(context));
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aRecoveredLockKeepsTheIdItsKeysWereCutFor(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final DoorLock lock = LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, false);

    breakDoor(context, DoorTestSupport.survivalPlayer(context));

    context.assertTrue(
        droppedLockIds(context).contains(lock.id()),
        "A recovered lock must keep its id so its old keys still work");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void breakingALockedDoorLeavesNoAttachmentBehind(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    breakDoor(context, DoorTestSupport.survivalPlayer(context));

    context.assertTrue(
        !DoorLocks.store(context.getWorld())
            .has(context.getAbsolutePos(LockTestSupport.LOWER_HALF)),
        "No lock entry should outlive the door it was fitted to");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void breakingALockedDoorInCreativeDropsNothing(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

    breakDoor(context, context.createMockPlayer(GameMode.CREATIVE));

    context.assertTrue(
        droppedLockIds(context).isEmpty(),
        "Creative breaking should drop nothing, exactly as vanilla does");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aDoorBlownUpHandsItsLockBackToo(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final DoorLock lock = LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);
    final BlockPos anchor = context.getAbsolutePos(LockTestSupport.LOWER_HALF);

    context
        .getWorld()
        .createExplosion(
            null,
            anchor.getX() + 0.5,
            anchor.getY() + 0.5,
            anchor.getZ() + 0.5,
            EXPLOSION_POWER,
            World.ExplosionSourceType.TNT);

    context.assertTrue(
        droppedLockIds(context).contains(lock.id()),
        "An explosion should hand the lock back like any other removal");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void aDoorReplacedByAnotherBlockHandsItsLockBack(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final DoorLock lock = LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, false);

    context.setBlockState(LockTestSupport.LOWER_HALF, Blocks.STONE);

    context.assertTrue(
        droppedLockIds(context).contains(lock.id()),
        "A door replaced outright should still give its lock back");
    context.assertTrue(
        !DoorLocks.store(context.getWorld())
            .has(context.getAbsolutePos(LockTestSupport.LOWER_HALF)),
        "No lock entry should outlive the door it was fitted to");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void withDroppingOffBreakingALockedDoorDestroysItsLock(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, true);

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

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void withDroppingOffAnUnlockedLockStillComesBack(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    final DoorLock lock = LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, false);

    LockTestSupport.withLockConfig(
        locks -> locks.withDropLockOnBreak(false),
        () -> {
          breakDoor(context, DoorTestSupport.survivalPlayer(context));
          context.assertTrue(
              droppedLockIds(context).contains(lock.id()),
              "Destroying the lock is the price of forcing a locked door, not of tidying up an open one");
        });
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.FRAME_TEMPLATE,
      batchId = BATCH,
      tickLimit = LockTestSupport.TICK_LIMIT)
  public void breakingAMultiBlockDoorDropsExactlyOneLock(TestContext context) {
    final DoorStructure structure = LockTestSupport.wideDoor(context);
    DoorLocks.put(
        context.getWorld(),
        structure.origin(),
        new DoorLock(LockTestSupport.FIRST, LockMetal.GOLD, true));

    breakAt(context, structure.posAt(2, 2), DoorTestSupport.survivalPlayer(context));

    context.assertTrue(
        droppedLockIdsNear(context, structure.origin()).size() == 1,
        "A wide door should give back one lock, not one per block");
    context.complete();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = BATCH,
      tickLimit = PISTON_TICK_LIMIT)
  public void aPistonDestroyingALockedDoorHandsItsLockBack(TestContext context) {
    context.setBlockState(
        PISTON, Blocks.PISTON.getDefaultState().with(FacingBlock.FACING, Direction.EAST));
    LockTestSupport.placeVanillaDoor(context, PUSHED);
    final BlockPos from = context.getAbsolutePos(PUSHED);
    final DoorLock lock = LockTestSupport.fit(context, PUSHED, true);

    context.putAndRemoveRedstoneBlock(POWER, POWERED_TICKS);

    context.runAtTick(
        PISTON_SETTLE_TICK,
        () -> {
          context.assertTrue(
              droppedLockIdsNear(context, from).contains(lock.id()),
              "A piston destroys a door rather than carrying it, so the lock should come back");
          context.assertTrue(
              !DoorLocks.store(context.getWorld()).has(from),
              "No lock entry should outlive the door it was fitted to");
          context.complete();
        });
  }

  private static void breakDoor(final TestContext context, final PlayerEntity player) {
    breakAt(context, context.getAbsolutePos(LockTestSupport.LOWER_HALF), player);
  }

  private static void breakAt(
      final TestContext context, final BlockPos pos, final PlayerEntity player) {
    final ServerWorld world = context.getWorld();
    PlayerBlockBreakEvents.BEFORE
        .invoker()
        .beforeBlockBreak(world, player, pos, world.getBlockState(pos), world.getBlockEntity(pos));

    world.breakBlock(pos, !player.isCreative(), player);
    PlayerBlockBreakEvents.AFTER
        .invoker()
        .afterBlockBreak(world, player, pos, world.getBlockState(pos), null);
  }

  private static List<UUID> droppedLockIds(final TestContext context) {
    return droppedLockIdsNear(context, context.getAbsolutePos(LockTestSupport.LOWER_HALF));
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
        .flatMap(Optional::stream)
        .toList();
  }
}
