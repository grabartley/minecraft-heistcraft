package com.grahambartley.moredoors.gametest.lock;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.config.PickingConfig;
import com.grahambartley.moredoors.gametest.ConnectedTestPlayer;
import com.grahambartley.moredoors.gametest.DoorTestSupport;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.pick.Lockpicks;
import com.grahambartley.moredoors.lock.pick.PickAttempts;
import com.grahambartley.moredoors.lock.pick.PickWear;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class LockPickingGameTest implements FabricGameTest {

  private static final String BATCH = "lock-picking";
  private static final String PICKING_OFF_BATCH = "lock-picking-off";
  private static final int TICK_LIMIT = 80;
  private static final int START_TICK = 4;
  private static final int SETTLED_TICK = 40;
  private static final BlockPos STAND = new BlockPos(2, 1, 3);
  private static final int POCKET_SLOT = 8;
  private static final double FAR_AWAY = 8.0;

  @BeforeBatch(batchId = BATCH)
  public void pickQuicklyAndNeverSnapByAccident(ServerWorld world) {
    pickFast(true);
  }

  @AfterBatch(batchId = BATCH)
  public void putThePickingConfigBack(ServerWorld world) {
    restorePickingDefaults();
  }

  @BeforeBatch(batchId = PICKING_OFF_BATCH)
  public void switchLockpickingOff(ServerWorld world) {
    pickFast(false);
  }

  @AfterBatch(batchId = PICKING_OFF_BATCH)
  public void switchLockpickingBackOn(ServerWorld world) {
    restorePickingDefaults();
  }

  private static void pickFast(final boolean pickingEnabled) {
    PickAttempts.shared().clear();
    LockTestSupport.applyLockConfig(
        locks ->
            locks
                .withPicking(
                    locks
                        .picking()
                        .withDurations(LockTestSupport.FAST_PICKS)
                        .withMinigameEnabled(false))
                .withLockpickingEnabled(pickingEnabled));
  }

  private static void restorePickingDefaults() {
    PickAttempts.shared().clear();
    LockTestSupport.applyLockConfig(
        locks ->
            locks
                .withPicking(PickingConfig.DEFAULT)
                .withLockpickingEnabled(LockConfig.DEFAULT_LOCKPICKING_ENABLED));
  }

  @CustomTestProvider
  public Collection<TestFunction> everyPickableTierOpensInTheEnd() {
    return List.of(LockMetal.GOLD, LockMetal.COPPER, LockMetal.IRON, LockMetal.DIAMOND).stream()
        .map(
            metal ->
                new TestFunction(
                    BATCH,
                    "lockpickinggametest.picksopen." + metal.metal(),
                    LockTestSupport.DOOR_TEMPLATE,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> pickingOpensTheLock(context, metal)))
        .toList();
  }

  private void pickingOpensTheLock(final TestContext context, final LockMetal metal) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, metal, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              !lockOn(context).orElseThrow().locked(),
              "A " + metal.metal() + " lock should have been picked open by now");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void holdingTheUseKeyIsSwallowedAndDoesNotRestartTheAttempt(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.DIAMOND, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        START_TICK + 1,
        () -> {
          final int spent = PickAttempts.shared().of(player.getUuid()).orElseThrow().elapsedTicks();
          context.assertTrue(
              use(context, player) == ActionResult.SUCCESS,
              "A repeated use while picking should be swallowed rather than passed on");
          context.assertEquals(
              spent,
              PickAttempts.shared().of(player.getUuid()).orElseThrow().elapsedTicks(),
              "A repeated use should not restart the attempt already running");
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              !lockOn(context).orElseThrow().locked(),
              "Holding the use key should carry the attempt through to the lock turning");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void pickingLeavesTheLockOnTheDoor(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.GOLD, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              lockOn(context).isPresent(),
              "Picking a lock open should not take the lock off the door");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void pickingLeavesThePickIntact(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.GOLD, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              0,
              Lockpicks.wearOf(player.getMainHandStack()),
              "A pick that turned the lock should come away unworn");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aHarderMetalIsStillLockedWhenASofterOneWouldBeOpen(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.DIAMOND, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        START_TICK + LockTestSupport.FAST_PICKS.ticksFor(PickTier.GOLD),
        () -> {
          context.assertTrue(
              lockOn(context).orElseThrow().locked(),
              "A diamond lock should still be shut when a gold one would already be open");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void netheriteIsRefusedWithoutStartingAnAttempt(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.NETHERITE, true);

    context.runAtTick(
        START_TICK,
        () -> {
          use(context, player);
          context.assertTrue(
              PickAttempts.shared().of(player.getUuid()).isEmpty(),
              "Netherite should fail at once rather than running a timer that cannot finish");
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              lockOn(context).orElseThrow().locked(), "No pick should ever turn netherite");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = PICKING_OFF_BATCH,
      tickLimit = TICK_LIMIT)
  public void withLockpickingOffAPickDoesNothing(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.GOLD, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PickAttempts.shared().of(player.getUuid()).isEmpty(),
              "With lockpicking switched off no attempt should ever start");
          context.assertTrue(
              lockOn(context).orElseThrow().locked(),
              "With lockpicking switched off the door should stay shut");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void walkingAwayEndsTheAttempt(TestContext context) {
    abandons(context, (player, world) -> player.setPosition(player.getPos().add(FAR_AWAY, 0, 0)));
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void puttingThePickAwayEndsTheAttempt(TestContext context) {
    abandons(context, (player, world) -> player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY));
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingTheDoorEndsTheAttempt(TestContext context) {
    abandons(
        context,
        (player, world) ->
            world.breakBlock(context.getAbsolutePos(LockTestSupport.LOWER_HALF), false));
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPickPutBackInTheBagStillWears(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.DIAMOND, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        START_TICK + 1,
        () -> {
          player.getInventory().setStack(POCKET_SLOT, player.getMainHandStack().copy());
          player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              PickWear.LETTING_GO,
              Lockpicks.wearOf(player.getInventory().getStack(POCKET_SLOT)),
              "Stowing the pick mid-attempt should still wear the pick in the bag");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlayerWithNoPickLeftIsToldTheyGaveUp(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.DIAMOND, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(START_TICK + 1, () -> player.getInventory().clear());
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PickAttempts.shared().of(player.getUuid()).isEmpty(),
              "Losing the pick entirely should end the attempt");
          context.assertTrue(
              player.getInventory().isEmpty(),
              "There was no pick left to break, so nothing should have been taken");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void creativeNeverWearsThePick(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    player.changeGameMode(GameMode.CREATIVE);
    lockedDoor(context, LockMetal.DIAMOND, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        START_TICK + 1, () -> player.setPosition(player.getPos().add(FAR_AWAY, 0, 0)));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              0,
              Lockpicks.wearOf(player.getMainHandStack()),
              "A creative player's pick should never wear");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anAttemptTakenAwayNeverWearsThePick(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.DIAMOND, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        START_TICK + 1,
        () ->
            context
                .getWorld()
                .breakBlock(context.getAbsolutePos(LockTestSupport.LOWER_HALF), false));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              0,
              Lockpicks.wearOf(player.getMainHandStack()),
              "A door broken out from under a player should never wear their pick");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void abandoningAnAttemptWearsThePick(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.DIAMOND, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        START_TICK + 1, () -> player.setPosition(player.getPos().add(FAR_AWAY, 0, 0)));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              PickWear.LETTING_GO,
              Lockpicks.wearOf(player.getMainHandStack()),
              "Letting go of an attempt should wear the pick");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void abandoningWithAWornOutPickSnapsIt(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    Lockpicks.setWear(
        player.getMainHandStack(),
        Lockpicks.conditionOf(player.getMainHandStack()).total() - PickWear.LETTING_GO);
    lockedDoor(context, LockMetal.DIAMOND, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        START_TICK + 1, () -> player.setPosition(player.getPos().add(FAR_AWAY, 0, 0)));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              player.getMainHandStack().isEmpty(),
              "A pick with no wear left should snap when the attempt is let go");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void disconnectingMidAttemptLeavesNothingBehind(TestContext context) {
    final ConnectedTestPlayer joined = joinAt(context);
    final ServerPlayerEntity player = readyToPick(context, joined.player());
    lockedDoor(context, LockMetal.DIAMOND, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        START_TICK + 1,
        () -> {
          context.assertTrue(
              PickAttempts.shared().of(player.getUuid()).isPresent(),
              "The attempt should be running before the player drops out");
          joined.close();
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PickAttempts.shared().of(player.getUuid()).isEmpty(),
              "A player who disconnects mid-attempt should leave no attempt behind");
          context.assertTrue(
              lockOn(context).orElseThrow().locked(),
              "A door must not fall open because the picker dropped out");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  private void abandons(final TestContext context, final Abandonment abandonment) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.DIAMOND, true);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(START_TICK + 1, () -> abandonment.apply(player, context.getWorld()));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PickAttempts.shared().of(player.getUuid()).isEmpty(),
              "An interrupted attempt should not be left running");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  private static void lockedDoor(
      final TestContext context, final LockMetal metal, final boolean locked) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, metal, locked);
  }

  private ServerPlayerEntity picker(final TestContext context) {
    final ConnectedTestPlayer joined = joinAt(context);
    return readyToPick(context, joined.player());
  }

  private ConnectedTestPlayer joinAt(final TestContext context) {
    context.setBlockState(STAND.down(), Blocks.STONE);
    context.setBlockState(STAND, Blocks.AIR);
    return ConnectedTestPlayer.join(context);
  }

  private ServerPlayerEntity readyToPick(
      final TestContext context, final ServerPlayerEntity player) {
    final BlockPos stand = context.getAbsolutePos(STAND);
    player.changeGameMode(GameMode.SURVIVAL);
    player.setNoGravity(true);
    player.refreshPositionAndAngles(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 0f, 0f);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));
    player.setSneaking(true);
    return player;
  }

  private static Optional<DoorLock> lockOn(final TestContext context) {
    return DoorLocks.store(context.getWorld())
        .get(context.getAbsolutePos(LockTestSupport.LOWER_HALF));
  }

  private static ActionResult use(final TestContext context, final ServerPlayerEntity player) {
    return UseBlockCallback.EVENT
        .invoker()
        .interact(
            player,
            context.getWorld(),
            Hand.MAIN_HAND,
            DoorTestSupport.hitOn(context, LockTestSupport.LOWER_HALF));
  }

  @FunctionalInterface
  private interface Abandonment {
    void apply(ServerPlayerEntity player, ServerWorld world);
  }
}
