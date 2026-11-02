package com.grahambartley.moredoors.gametest.lock;

import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.gametest.ConnectedTestPlayer;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.pick.Lockpicks;
import com.grahambartley.moredoors.lock.pick.PickAttempts;
import com.grahambartley.moredoors.lock.pick.PickControl;
import com.grahambartley.moredoors.lock.pick.PickPuzzle;
import com.grahambartley.moredoors.lock.pick.PickWear;
import com.grahambartley.moredoors.lock.pick.PuzzleAttempt;
import com.grahambartley.moredoors.lock.pick.PuzzleAttempts;
import com.grahambartley.moredoors.lock.pick.PuzzleDifficulty;
import com.grahambartley.moredoors.lock.pick.PuzzlePicking;
import com.grahambartley.moredoors.menu.LockpickingScreenHandler;
import com.grahambartley.moredoors.network.PickControlPayload;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;

public final class LockpickingMinigameGameTest implements FabricGameTest {

  private static final String BATCH = "lock-minigame";
  private static final String OFF_BATCH = "lock-minigame-off";
  private static final String SWITCHED_BATCH = "lock-minigame-switched";
  private static final int TICK_LIMIT = 220;
  private static final int START_TICK = 4;
  private static final int WORK_TICK = 8;
  private static final int CHECK_TICK = 12;
  private static final int OPENED_TICK = 40;
  private static final int SETTLED_TICK = 200;
  private static final int SWEET_ANGLE = 60;
  private static final int MISSED_ANGLE = 170;
  private static final int NEAR_ANGLE = 74;
  private static final PuzzleDifficulty KNOWN_DIFFICULTY = new PuzzleDifficulty(5, 20, 10);
  private static final PickPuzzle KNOWN_LOCK = new PickPuzzle(SWEET_ANGLE, KNOWN_DIFFICULTY);

  @BeforeBatch(batchId = BATCH)
  public void openTheMinigame(ServerWorld world) {
    MinigameTestSupport.picking(true);
  }

  @AfterBatch(batchId = BATCH)
  public void putTheConfigBack(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  @BeforeBatch(batchId = OFF_BATCH)
  public void switchTheMinigameOff(ServerWorld world) {
    MinigameTestSupport.picking(false);
  }

  @AfterBatch(batchId = OFF_BATCH)
  public void switchTheMinigameBackOn(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  @BeforeBatch(batchId = SWITCHED_BATCH)
  public void startTheSwitchedBatchOnTheMinigame(ServerWorld world) {
    MinigameTestSupport.picking(true);
  }

  @AfterBatch(batchId = SWITCHED_BATCH)
  public void putTheConfigBackAfterSwitching(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = SWITCHED_BATCH,
      tickLimit = TICK_LIMIT)
  public void anOperatorSwitchingToTheTimerMidAttemptCostsThePickNothing(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        START_TICK + 2,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isPresent(),
              "The attempt should be open before the operator switches mode");
          LockTestSupport.applyLockConfig(
              locks -> locks.withPicking(locks.picking().withMinigameEnabled(false)));
        });
    context.runAtTick(
        CHECK_TICK,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "Switching to the timer should end the minigame attempt");
          context.assertEquals(
              0,
              Lockpicks.wearOf(player.getStackInHand(Hand.MAIN_HAND)),
              "A mode change is not the player's doing, so the pick should lose nothing");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void usingAPickOpensTheMinigame(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.IRON);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        START_TICK + 1,
        () -> {
          context.assertTrue(
              player.currentScreenHandler instanceof LockpickingScreenHandler,
              "A pick attempt should open the lockpicking screen");
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isPresent(),
              "The server should hold the puzzle behind the screen");
          context.assertTrue(
              PickAttempts.shared().of(player.getUuid()).isEmpty(),
              "The minigame replaces the timer rather than running alongside it");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void netheriteNeverOpensTheMinigame(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.NETHERITE);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        START_TICK + 1,
        () -> {
          context.assertFalse(
              player.currentScreenHandler instanceof LockpickingScreenHandler,
              "Netherite should never open a puzzle that cannot be solved");
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "Netherite should leave no attempt behind");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theLockIsTheDifficultyItsMetalCallsFor(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.DIAMOND);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        START_TICK + 1,
        () -> {
          context.assertTrue(
              PuzzleDifficulty.of(PickTier.DIAMOND, LockItems.lockpick().rating())
                  .equals(MinigameTestSupport.attemptOf(player).puzzle().difficulty()),
              "A diamond lock should play at diamond difficulty for the pick in hand");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void turningInTheSweetSpotUnlocksTheDoor(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);

    context.runAtTick(
        WORK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(SWEET_ANGLE, true)));
    context.runAtTick(
        OPENED_TICK,
        () -> {
          context.assertFalse(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "Turning at the sweet spot should unlock the door");
          context.assertTrue(
              MinigameTestSupport.lockOn(context).isPresent(),
              "A picked lock should stay on the door");
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "A solved lock should end the attempt");
          context.assertEquals(
              0,
              Lockpicks.wearOf(player.getStackInHand(Hand.MAIN_HAND)),
              "A clean pick should cost nothing");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theSolvedScreenStaysUpWithNoPenaltyWhenClosed(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);

    context.runAtTick(
        WORK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(SWEET_ANGLE, true)));
    context.runAtTick(
        OPENED_TICK,
        () -> {
          context.assertTrue(
              player.currentScreenHandler instanceof LockpickingScreenHandler,
              "The screen should stay up so the player sees the lock open");
          player.closeHandledScreen();
          context.assertEquals(
              0,
              Lockpicks.wearOf(player.getStackInHand(Hand.MAIN_HAND)),
              "Closing a solved screen is not giving up");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void turningAwayFromTheSweetSpotNeverOpensTheLock(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);
    context.runAtTick(START_TICK, () -> player.getStackInHand(Hand.MAIN_HAND).setCount(16));

    context.runAtTick(
        WORK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(NEAR_ANGLE, true)));
    context.runAtTick(
        OPENED_TICK,
        () -> {
          context.assertTrue(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "A miss should leave the lock shut");
          context.assertTrue(
              MinigameTestSupport.attemptOf(player).turn() < PickPuzzle.OPEN_TURN,
              "A miss should stop short of the open turn");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void movingThePickMidTurnCannotCheatTheSweetSpot(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);

    context.runAtTick(
        WORK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(MISSED_ANGLE, true)));
    context.runAtTick(
        CHECK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(SWEET_ANGLE, true)));
    context.runAtTick(
        CHECK_TICK + 3,
        () -> {
          context.assertEquals(
              MISSED_ANGLE,
              MinigameTestSupport.attemptOf(player).heldAngle(),
              "Aiming at the sweet spot while the lock is turned should count for nothing");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aFullStrainBarBreaksThePickAndEndsTheAttemptWhenNoneAreLeft(TestContext context) {
    final ServerPlayerEntity player =
        MinigameTestSupport.knownLockPicker(context, LockMetal.IRON, KNOWN_LOCK, START_TICK);

    context.runAtTick(
        WORK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(MISSED_ANGLE, true)));
    context.runAtTick(
        WORK_TICK + 2 + KNOWN_DIFFICULTY.ticksToSnap() + 1,
        () -> {
          context.assertTrue(
              player.getStackInHand(Hand.MAIN_HAND).isEmpty(), "A full bar should break the pick");
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "With no picks left the attempt should end");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBrokenPickLoadsTheNextOneFromTheStackForAnotherTry(TestContext context) {
    final ServerPlayerEntity player =
        MinigameTestSupport.knownLockPicker(context, LockMetal.IRON, KNOWN_LOCK, START_TICK);
    context.runAtTick(START_TICK, () -> player.getStackInHand(Hand.MAIN_HAND).setCount(3));

    context.runAtTick(
        WORK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(MISSED_ANGLE, true)));
    context.runAtTick(
        WORK_TICK + 2 + KNOWN_DIFFICULTY.ticksToSnap() + 1,
        () -> {
          context.assertEquals(
              2, player.getStackInHand(Hand.MAIN_HAND).getCount(), "One pick should be gone");
          context.assertEquals(
              0,
              Lockpicks.wearOf(player.getStackInHand(Hand.MAIN_HAND)),
              "The next pick should be fresh");
          context.assertTrue(
              MinigameTestSupport.attemptOf(player).isReloading(), "The next pick should load");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPickWornFromAStackLeavesItAsASingleItem(TestContext context) {
    final ServerPlayerEntity player =
        MinigameTestSupport.knownLockPicker(context, LockMetal.IRON, KNOWN_LOCK, START_TICK);
    context.runAtTick(START_TICK, () -> player.getStackInHand(Hand.MAIN_HAND).setCount(3));

    context.runAtTick(
        WORK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(MISSED_ANGLE, true)));
    context.runAtTick(WORK_TICK + 4, () -> player.closeHandledScreen());
    context.runAtTick(
        WORK_TICK + 6,
        () -> {
          final ItemStack hand = player.getStackInHand(Hand.MAIN_HAND);
          context.assertEquals(2, hand.getCount(), "The stack should give up one pick");
          context.assertEquals(0, Lockpicks.wearOf(hand), "The stack should stay unworn");
          final ItemStack worn =
              player.getInventory().main.stream()
                  .filter(stack -> Lockpicks.isLockpick(stack) && Lockpicks.wearOf(stack) > 0)
                  .findFirst()
                  .orElseThrow();
          context.assertEquals(1, worn.getCount(), "The worn pick should stand alone");
          context.assertEquals(1, worn.getMaxCount(), "A worn pick should not stack");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBrokenPickPullsASparePickFromTheInventory(TestContext context) {
    final ServerPlayerEntity player =
        MinigameTestSupport.knownLockPicker(context, LockMetal.IRON, KNOWN_LOCK, START_TICK);
    context.runAtTick(
        START_TICK, () -> player.getInventory().setStack(9, new ItemStack(LockItems.lockpick())));

    context.runAtTick(
        WORK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(MISSED_ANGLE, true)));
    context.runAtTick(
        WORK_TICK + 2 + KNOWN_DIFFICULTY.ticksToSnap() + 1,
        () -> {
          context.assertTrue(
              Lockpicks.isLockpick(player.getMainHandStack()), "The spare should reach the hand");
          context.assertTrue(
              player.getInventory().getStack(9).isEmpty(), "The spare should leave its slot");
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isPresent(), "The attempt carries on");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void lettingGoOfTheTurnBeforeAFullBarCostsNothingYet(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);

    context.runAtTick(
        WORK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(MISSED_ANGLE, true)));
    context.runAtTick(
        WORK_TICK + KNOWN_DIFFICULTY.ticksToSnap() / 2,
        () -> MinigameTestSupport.steer(player, new PickControl(MISSED_ANGLE, false)));
    context.runAtTick(
        OPENED_TICK,
        () -> {
          context.assertEquals(
              0,
              Lockpicks.wearOf(player.getStackInHand(Hand.MAIN_HAND)),
              "Letting go before a slip should charge nothing until the attempt ends");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void forcingAStuckLockSnapsASpentPick(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);
    context.runAtTick(
        START_TICK,
        () -> {
          final ItemStack pick = player.getStackInHand(Hand.MAIN_HAND);
          Lockpicks.setWear(pick, Lockpicks.conditionOf(pick).total() - 1);
        });

    context.runAtTick(
        WORK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(MISSED_ANGLE, true)));
    context.runAtTick(
        OPENED_TICK,
        () -> {
          context.assertTrue(
              player.getStackInHand(Hand.MAIN_HAND).isEmpty(),
              "A spent pick should snap in the player's hand");
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "A snapped pick should end the attempt");
          context.assertTrue(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "A snapped pick should leave the lock shut");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void closingTheSnappedScreenChangesNothing(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);
    context.runAtTick(
        START_TICK,
        () -> {
          final ItemStack pick = player.getStackInHand(Hand.MAIN_HAND);
          Lockpicks.setWear(pick, Lockpicks.conditionOf(pick).total() - 1);
        });

    context.runAtTick(
        WORK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(MISSED_ANGLE, true)));
    context.runAtTick(
        OPENED_TICK,
        () -> {
          context.assertTrue(
              player.currentScreenHandler instanceof LockpickingScreenHandler,
              "The screen should stay up so the player sees the pick snap");
          player.closeHandledScreen();
          context.assertTrue(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "Closing a snapped screen should leave the lock shut");
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "Closing a snapped screen should leave no attempt behind");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aimingCostsNothing(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);

    context.runAtTick(
        WORK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(MISSED_ANGLE, false)));
    context.runAtTick(
        CHECK_TICK, () -> MinigameTestSupport.steer(player, new PickControl(SWEET_ANGLE, false)));
    context.runAtTick(
        OPENED_TICK,
        () -> {
          context.assertEquals(
              0,
              Lockpicks.wearOf(player.getStackInHand(Hand.MAIN_HAND)),
              "Moving the pick around should be free");
          context.assertEquals(
              0, MinigameTestSupport.attemptOf(player).turn(), "Aiming should not turn the lock");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void controlQuotedForAnotherScreenIsIgnored(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);

    context.runAtTick(
        WORK_TICK,
        () ->
            PuzzlePicking.steer(
                player,
                new PickControlPayload(
                    player.currentScreenHandler.syncId + 7, new PickControl(SWEET_ANGLE, true))));
    context.runAtTick(
        OPENED_TICK,
        () -> {
          context.assertEquals(
              0,
              MinigameTestSupport.attemptOf(player).turn(),
              "Control quoting somebody else's screen moves nothing");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void closingTheScreenEndsTheAttempt(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(START_TICK + 2, player::closeHandledScreen);
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "Walking away from the screen should end the attempt");
          context.assertTrue(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "An abandoned lock should stay shut");
          context.assertEquals(
              PickWear.LETTING_GO,
              Lockpicks.wearOf(player.getStackInHand(Hand.MAIN_HAND)),
              "Walking away from the screen should wear the pick like any abandoned attempt");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingTheDoorEndsTheMinigame(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        START_TICK + 2,
        () ->
            context
                .getWorld()
                .breakBlock(context.getAbsolutePos(LockTestSupport.LOWER_HALF), false));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "A door broken out from under the player should end the attempt");
          context.assertFalse(
              player.currentScreenHandler instanceof LockpickingScreenHandler,
              "A door broken out from under the player should close the screen");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void beingMovedAwayFromTheDoorEndsTheAttempt(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(START_TICK + 2, () -> player.setPosition(player.getPos().add(8.0, 0.0, 0.0)));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "A player carried away from the door should not keep picking it");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anAttemptWithNoScreenBehindItEndsRatherThanPosingForever(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(
        START_TICK,
        () ->
            PuzzleAttempts.shared()
                .open(
                    player.getUuid(),
                    PuzzleAttempt.starting(
                        MinigameTestSupport.lockOn(context).orElseThrow().id(),
                        player.getServerWorld().getRegistryKey(),
                        context.getAbsolutePos(LockTestSupport.LOWER_HALF),
                        player.getPos(),
                        KNOWN_LOCK,
                        LockItems.lockpick().rating(),
                        Lockpicks.conditionOf(new ItemStack(LockItems.lockpick())))));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "An attempt that outlived its screen, as a respawn leaves it, should end itself");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void disconnectingWithNoStrainCostsNothingAndLeavesNothingBehind(TestContext context) {
    final ConnectedTestPlayer joined = MinigameTestSupport.joinAt(context);
    final ServerPlayerEntity player = MinigameTestSupport.readyToPick(context, joined.player());
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        START_TICK + 2,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isPresent(),
              "The puzzle should be open before the player drops out");
          joined.close();
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "A player who drops out mid-puzzle should leave no attempt behind");
          context.assertEquals(
              0,
              Lockpicks.wearOf(player.getStackInHand(Hand.MAIN_HAND)),
              "A clean pick owes nothing when the player drops out");
          context.assertTrue(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "A door must not fall open because the picker dropped out");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = OFF_BATCH,
      tickLimit = TICK_LIMIT)
  public void withTheMinigameOffTheTimerRunsInstead(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.DIAMOND);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        START_TICK + 1,
        () -> {
          context.assertFalse(
              player.currentScreenHandler instanceof LockpickingScreenHandler,
              "With the minigame off no screen should open");
          context.assertTrue(
              PickAttempts.shared().of(player.getUuid()).isPresent(),
              "With the minigame off the timer should carry the attempt");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  private static ServerPlayerEntity knownLockPicker(final TestContext context) {
    return MinigameTestSupport.knownLockPicker(context, LockMetal.GOLD, KNOWN_LOCK, START_TICK);
  }

  private static ServerPlayerEntity knownLockPicker(
      final TestContext context, final LockMetal metal) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, metal);
    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(START_TICK + 1, () -> MinigameTestSupport.knownLock(player, KNOWN_LOCK));
    return player;
  }
}
