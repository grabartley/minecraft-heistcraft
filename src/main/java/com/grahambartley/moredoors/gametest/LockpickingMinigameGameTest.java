package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PickAttempts;
import com.grahambartley.moredoors.lock.PickPuzzle;
import com.grahambartley.moredoors.lock.PuzzleAttempt;
import com.grahambartley.moredoors.lock.PuzzleAttempts;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import com.grahambartley.moredoors.lock.PuzzlePicking;
import com.grahambartley.moredoors.menu.LockpickingScreenHandler;
import com.grahambartley.moredoors.network.PickPinPayload;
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
  private static final String SNAPPING_BATCH = "lock-minigame-snapping";
  private static final int TICK_LIMIT = 140;
  private static final int START_TICK = 4;
  private static final int FIRST_SUBMIT_TICK = 10;
  private static final int SUBMIT_SPACING = 6;
  private static final int SETTLED_TICK = 120;

  @BeforeBatch(batchId = BATCH)
  public void openTheMinigame(ServerWorld world) {
    MinigameTestSupport.picking(true, 0.0f);
  }

  @AfterBatch(batchId = BATCH)
  public void putTheConfigBack(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  @BeforeBatch(batchId = OFF_BATCH)
  public void switchTheMinigameOff(ServerWorld world) {
    MinigameTestSupport.picking(false, 0.0f);
  }

  @AfterBatch(batchId = OFF_BATCH)
  public void switchTheMinigameBackOn(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  @BeforeBatch(batchId = SNAPPING_BATCH)
  public void makeEveryBindSnapThePick(ServerWorld world) {
    MinigameTestSupport.picking(true, 1.0f);
  }

  @AfterBatch(batchId = SNAPPING_BATCH)
  public void putTheBreakChanceBack(ServerWorld world) {
    MinigameTestSupport.restore();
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
          context.complete();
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
          context.complete();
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
          final PuzzleDifficulty expected = PuzzleDifficulty.of(PickTier.DIAMOND);
          final PuzzleAttempt attempt = PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();

          context.assertEquals(
              expected.pins(), attempt.puzzle().pins(), "A diamond lock should have its own pins");
          context.assertEquals(
              expected.tolerance(),
              attempt.puzzle().tolerance(),
              "A diamond lock should have its own tolerance");
          context.complete();
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void solvingEveryPinTurnsTheLock(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(START_TICK + 1, () -> submitEverySetPoint(context, player));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertFalse(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "Setting every pin at its own set point should turn the lock");
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "A solved lock should leave no attempt behind");
          context.complete();
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aClientCannotReportASuccessItNeverEarned(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        FIRST_SUBMIT_TICK,
        () -> {
          final PuzzleAttempt attempt = PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();
          for (int pin = attempt.puzzle().pins() - 1; pin >= 0; pin--) {
            submit(player, pin, attempt.puzzle().setPoints().get(pin));
          }
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "Claiming the last pin first must not turn the lock");
          context.assertEquals(
              0,
              PuzzleAttempts.shared().of(player.getUuid()).orElseThrow().pinsSet(),
              "A submission for a pin the player is not on should set nothing");
          context.complete();
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSubmissionForAnotherScreenIsIgnored(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        FIRST_SUBMIT_TICK,
        () -> {
          final PuzzleAttempt attempt = PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();
          PuzzlePicking.submit(
              player,
              new PickPinPayload(
                  player.currentScreenHandler.syncId + 7, 0, attempt.puzzle().setPoints().get(0)));
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              0,
              PuzzleAttempts.shared().of(player.getUuid()).orElseThrow().pinsSet(),
              "A submission quoting somebody else's screen should set nothing");
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = SNAPPING_BATCH,
      tickLimit = TICK_LIMIT)
  public void aLateClickForAPinAlreadySetCostsNothing(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        FIRST_SUBMIT_TICK,
        () -> {
          final PuzzleAttempt attempt = PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();
          submit(player, 0, attempt.puzzle().setPoints().get(0));
        });
    context.runAtTick(
        FIRST_SUBMIT_TICK + SUBMIT_SPACING,
        () -> {
          final PuzzleAttempt attempt = PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();
          submit(player, 0, attempt.puzzle().setPoints().get(0));
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              MinigameTestSupport.PICKS_CARRIED,
              player.getMainHandStack().getCount(),
              "A click that arrived late for a pin already set must never cost a pick");
          context.assertEquals(
              1,
              PuzzleAttempts.shared().of(player.getUuid()).orElseThrow().pinsSet(),
              "A late click should leave the progress exactly as it was");
          context.complete();
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSecondSubmissionInTheSameTickIsIgnored(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        FIRST_SUBMIT_TICK,
        () -> {
          final PuzzleAttempt attempt = PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();
          submit(player, 0, attempt.puzzle().setPoints().get(0));
          submit(player, 1, attempt.puzzle().setPoints().get(1));
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              1,
              PuzzleAttempts.shared().of(player.getUuid()).orElseThrow().pinsSet(),
              "Only the first submission of a tick should count");
          context.complete();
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
                        new PickPuzzle(java.util.List.of(20, 50), 5))));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "An attempt that outlived its screen, as a respawn leaves it, should end itself");
          context.complete();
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
          context.complete();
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
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = SNAPPING_BATCH,
      tickLimit = TICK_LIMIT)
  public void aBindingPinSnapsThePickAndClosesTheScreen(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        FIRST_SUBMIT_TICK,
        () -> {
          final PuzzleAttempt attempt = PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();
          submit(player, 0, wrongPositionFor(attempt));
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              MinigameTestSupport.PICKS_CARRIED - 1,
              player.getMainHandStack().getCount(),
              "A bind at a certain break chance should cost the player a pick");
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "A snapped pick should end the attempt");
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = SNAPPING_BATCH,
      tickLimit = TICK_LIMIT)
  public void puttingThePickAwayEndsTheAttemptAndCostsAPick(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        START_TICK + 2,
        () -> {
          player.getInventory().setStack(8, player.getMainHandStack().copy());
          player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "Putting the pick away should end the attempt");
          context.assertEquals(
              MinigameTestSupport.PICKS_CARRIED - 1,
              player.getInventory().getStack(8).getCount(),
              "Letting go of the attempt should cost the player a pick");
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = SNAPPING_BATCH,
      tickLimit = TICK_LIMIT)
  public void disconnectingMidPuzzleCostsNothingAndLeavesNothingBehind(TestContext context) {
    final ConnectedTestPlayer joined = MinigameTestSupport.joinAt(context);
    context.addFinalTask(joined::close);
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
              MinigameTestSupport.PICKS_CARRIED,
              player.getMainHandStack().getCount(),
              "Dropping out is outside the player's control and must never cost a pick");
          context.assertTrue(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "A door must not fall open because the picker dropped out");
          context.complete();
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
          context.assertFalse(
              player.currentScreenHandler instanceof LockpickingScreenHandler,
              "A player carried away from the door should have the screen closed");
          context.complete();
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPositionOffTheTrackNeverSetsAPin(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(FIRST_SUBMIT_TICK, () -> submit(player, 0, Integer.MIN_VALUE));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "A position no pick could reach must never turn the lock");
          context.complete();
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
          context.complete();
        });
  }

  private void submitEverySetPoint(final TestContext context, final ServerPlayerEntity player) {
    final PuzzleAttempt attempt = PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();
    for (int pin = 0; pin < attempt.puzzle().pins(); pin++) {
      final int index = pin;
      context.runAtTick(
          FIRST_SUBMIT_TICK + (long) pin * SUBMIT_SPACING,
          () -> submit(player, index, attempt.puzzle().setPoints().get(index)));
    }
  }

  private static int wrongPositionFor(final PuzzleAttempt attempt) {
    final int setPoint = attempt.puzzle().setPoints().get(0);
    final int away = setPoint + attempt.puzzle().tolerance() + 1;
    return away <= PuzzleDifficulty.TRACK_LENGTH
        ? away
        : setPoint - attempt.puzzle().tolerance() - 1;
  }

  private static void submit(final ServerPlayerEntity player, final int pin, final int position) {
    PuzzlePicking.submit(
        player, new PickPinPayload(player.currentScreenHandler.syncId, pin, position));
  }
}
