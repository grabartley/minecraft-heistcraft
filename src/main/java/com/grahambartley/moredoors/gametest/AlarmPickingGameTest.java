package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.LockTamper;
import com.grahambartley.moredoors.lock.LockTamperEvents;
import com.grahambartley.moredoors.lock.Lockpicks;
import com.grahambartley.moredoors.lock.PickControl;
import com.grahambartley.moredoors.lock.PickPuzzle;
import com.grahambartley.moredoors.lock.PuzzleAttempt;
import com.grahambartley.moredoors.lock.PuzzleAttempts;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import com.grahambartley.moredoors.lock.PuzzlePicking;
import com.grahambartley.moredoors.network.PickControlPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class AlarmPickingGameTest implements FabricGameTest {

  private static final String MINIGAME_BATCH = "alarm-minigame";
  private static final String TIMER_BATCH = "alarm-timer";
  private static final String TEMPLATE = LockTestSupport.DOOR_TEMPLATE;
  private static final int TICK_LIMIT = 100;
  private static final int START_TICK = 4;
  private static final int WORK_TICK = 8;
  private static final int CHECK_TICK = 40;
  private static final int SWEET_ANGLE = 60;
  private static final int MISSED_ANGLE = 170;
  private static final PickPuzzle KNOWN_LOCK =
      new PickPuzzle(SWEET_ANGLE, new PuzzleDifficulty(5, 20, 10));
  private static final Map<BlockPos, List<LockTamper>> TAMPERS = new ConcurrentHashMap<>();

  private static boolean listening;

  @BeforeBatch(batchId = MINIGAME_BATCH)
  public void openTheMinigame(ServerWorld world) {
    listen();
    MinigameTestSupport.picking(true);
  }

  @AfterBatch(batchId = MINIGAME_BATCH)
  public void closeTheMinigame(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  @BeforeBatch(batchId = TIMER_BATCH)
  public void useTheTimer(ServerWorld world) {
    listen();
    MinigameTestSupport.picking(false);
    LockTestSupport.applyLockConfig(
        locks -> locks.withPicking(locks.picking().withDurations(LockTestSupport.FAST_PICKS)));
  }

  @AfterBatch(batchId = TIMER_BATCH)
  public void leaveTheTimer(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  private static synchronized void listen() {
    if (!listening) {
      listening = true;
      LockTamperEvents.TAMPERED.register(
          (world, anchor, tamper, player) ->
              TAMPERS.computeIfAbsent(anchor, ignored -> new ArrayList<>()).add(tamper));
    }
  }

  private static BlockPos alarmedDoor(final TestContext context, final LockMetal metal) {
    final BlockPos anchor = context.getAbsolutePos(LockTestSupport.LOWER_HALF);
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    DoorLocks.put(
        context.getWorld(), anchor, new DoorLock(LockTestSupport.FIRST, metal, true, true));
    TAMPERS.remove(anchor);
    return anchor;
  }

  private static void knownLock(final ServerPlayerEntity player) {
    final PuzzleAttempt attempt = PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();
    PuzzleAttempts.shared()
        .replace(
            player.getUuid(),
            PuzzleAttempt.starting(
                attempt.lockId(),
                attempt.world(),
                attempt.anchor(),
                attempt.origin(),
                KNOWN_LOCK,
                attempt.rating(),
                attempt.condition()));
  }

  private static void steer(final ServerPlayerEntity player, final int angle) {
    PuzzlePicking.steer(
        player,
        new PickControlPayload(player.currentScreenHandler.syncId, new PickControl(angle, true)));
  }

  private static void assertTampers(
      final TestContext context, final BlockPos anchor, final List<LockTamper> expected) {
    context.assertTrue(
        expected.equals(TAMPERS.getOrDefault(anchor, List.of())),
        "Expected " + expected + " but saw " + TAMPERS.get(anchor));
  }

  @GameTest(templateName = TEMPLATE, batchId = MINIGAME_BATCH, tickLimit = TICK_LIMIT)
  public void aForcedMissSlips(TestContext context) {
    final BlockPos anchor = alarmedDoor(context, LockMetal.GOLD);
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(START_TICK + 1L, () -> knownLock(player));
    context.runAtTick(WORK_TICK, () -> steer(player, MISSED_ANGLE));
    context.runAtTick(
        CHECK_TICK,
        () -> {
          context.assertTrue(
              !TAMPERS.getOrDefault(anchor, List.of()).isEmpty()
                  && TAMPERS.get(anchor).stream().allMatch(LockTamper.SNAPPED::equals),
              "A forced miss should snap, saw " + TAMPERS.get(anchor));
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = MINIGAME_BATCH, tickLimit = TICK_LIMIT)
  public void aCleanPickFiresNothing(TestContext context) {
    final BlockPos anchor = alarmedDoor(context, LockMetal.GOLD);
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(START_TICK + 1L, () -> knownLock(player));
    context.runAtTick(WORK_TICK, () -> steer(player, SWEET_ANGLE));
    context.runAtTick(
        CHECK_TICK,
        () -> {
          context.assertFalse(
              DoorLocks.at(context.getWorld(), anchor).orElseThrow().locked(),
              "The pick should have opened it");
          assertTampers(context, anchor, List.of());
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = MINIGAME_BATCH, tickLimit = TICK_LIMIT)
  public void aSnappedPickFiresOnce(TestContext context) {
    final BlockPos anchor = alarmedDoor(context, LockMetal.GOLD);
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    final ItemStack pick = player.getStackInHand(Hand.MAIN_HAND);
    Lockpicks.setWear(pick, Lockpicks.conditionOf(pick).total() - 1);
    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(START_TICK + 1L, () -> knownLock(player));
    context.runAtTick(WORK_TICK, () -> steer(player, MISSED_ANGLE));
    context.runAtTick(
        CHECK_TICK,
        () -> {
          assertTampers(context, anchor, List.of(LockTamper.SNAPPED));
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = MINIGAME_BATCH, tickLimit = TICK_LIMIT)
  public void closingTheMinigameFiresOnce(TestContext context) {
    final BlockPos anchor = alarmedDoor(context, LockMetal.GOLD);
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(WORK_TICK, player::closeHandledScreen);
    context.runAtTick(
        CHECK_TICK,
        () -> {
          context.assertTrue(
              List.of(List.of(LockTamper.GAVE_UP), List.of(LockTamper.SNAPPED))
                  .contains(TAMPERS.getOrDefault(anchor, List.of())),
              "One give up expected, saw " + TAMPERS.get(anchor));
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = TIMER_BATCH, tickLimit = TICK_LIMIT)
  public void putAwayPartWayFiresOnce(TestContext context) {
    final BlockPos anchor = alarmedDoor(context, LockMetal.DIAMOND);
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        START_TICK + 1L, () -> player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY));
    context.runAtTick(
        CHECK_TICK,
        () -> {
          assertTampers(context, anchor, List.of(LockTamper.GAVE_UP));
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = TIMER_BATCH, tickLimit = TICK_LIMIT)
  public void aFinishedTimerFiresNothing(TestContext context) {
    final BlockPos anchor = alarmedDoor(context, LockMetal.GOLD);
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        CHECK_TICK,
        () -> {
          context.assertFalse(
              DoorLocks.at(context.getWorld(), anchor).orElseThrow().locked(),
              "The pick should have finished");
          assertTampers(context, anchor, List.of());
          ConnectedTestPlayer.finish(context, player);
        });
  }
}
