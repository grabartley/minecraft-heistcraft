package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.LockPin;
import com.grahambartley.moredoors.lock.PickAttempts;
import com.grahambartley.moredoors.lock.PickControl;
import com.grahambartley.moredoors.lock.PickPuzzle;
import com.grahambartley.moredoors.lock.PickWear;
import com.grahambartley.moredoors.lock.PinFeel;
import com.grahambartley.moredoors.lock.PuzzleAttempt;
import com.grahambartley.moredoors.lock.PuzzleAttempts;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import com.grahambartley.moredoors.lock.PuzzlePicking;
import com.grahambartley.moredoors.menu.LockpickingScreenHandler;
import com.grahambartley.moredoors.network.PickControlPayload;
import java.util.List;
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
  private static final int TICK_LIMIT = 220;
  private static final int START_TICK = 4;
  private static final int WORK_TICK = 8;
  private static final int CHECK_TICK = 12;
  private static final int SETTLED_TICK = 200;
  private static final int FIRST_PIN = 1;
  private static final int SECOND_PIN = 0;
  private static final int LAST_PIN = 2;
  private static final int SEIZING_TENSION = PuzzleDifficulty.MOST_TENSION;
  private static final PickPuzzle KNOWN_LOCK =
      new PickPuzzle(
          List.of(new LockPin(10, 2, 3), new LockPin(8, 1, 2), new LockPin(12, 3, 4)),
          List.of(FIRST_PIN, SECOND_PIN, LAST_PIN),
          2);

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
          final PuzzleDifficulty expected = PuzzleDifficulty.of(PickTier.DIAMOND);
          final PickPuzzle puzzle = attemptOf(player).puzzle();

          context.assertEquals(
              expected.pins(), puzzle.size(), "A diamond lock should have its own pins");
          context.assertEquals(
              expected.window(), puzzle.window(), "A diamond lock should have its own window");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void liftingEachBindingPinToItsShearLineTurnsTheLock(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(WORK_TICK, () -> solve(player, attemptOf(player).puzzle()));
    context.runAtTick(
        CHECK_TICK,
        () -> {
          context.assertFalse(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "Setting every pin in its binding order should turn the lock");
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "A turned lock should leave no attempt behind");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPinLiftedOutOfTurnNeverSets(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);

    context.runAtTick(
        WORK_TICK,
        () -> {
          final LockPin early = KNOWN_LOCK.pin(SECOND_PIN);
          lift(player, SECOND_PIN, early.lightest(), early.shearLine());
        });
    context.runAtTick(
        CHECK_TICK,
        () -> {
          context.assertEquals(
              0, attemptOf(player).pinsSet(), "A pin that is not binding yet should not set");
          context.assertEquals(
              PinFeel.SPRINGY, attemptOf(player).feel(), "A pin out of turn should feel springy");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void tooLittleTensionLetsTheBindingPinSlipBack(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);

    context.runAtTick(
        WORK_TICK,
        () -> {
          final LockPin last = KNOWN_LOCK.pin(LAST_PIN);
          lift(player, FIRST_PIN, KNOWN_LOCK.pin(FIRST_PIN).lightest(), 9);
          lift(player, SECOND_PIN, KNOWN_LOCK.pin(SECOND_PIN).lightest(), 10);
          lift(player, LAST_PIN, last.lightest() - 1, last.shearLine());
        });
    context.runAtTick(
        CHECK_TICK,
        () -> {
          context.assertEquals(
              2, attemptOf(player).pinsSet(), "Too light a tension should never set a pin");
          context.assertTrue(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "Too light a tension should never turn the lock");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void tooMuchTensionSeizesTheBindingPin(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);

    context.runAtTick(
        WORK_TICK,
        () -> lift(player, FIRST_PIN, SEIZING_TENSION, KNOWN_LOCK.pin(FIRST_PIN).shearLine()));
    context.runAtTick(
        CHECK_TICK,
        () -> {
          context.assertEquals(
              0, attemptOf(player).pinsSet(), "A seized pin should not rise to set");
          context.assertEquals(
              PinFeel.SEIZED, attemptOf(player).feel(), "Too much tension should seize the pin");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void liftingPastTheWindowOversetsUntilTheTensionIsDropped(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);
    final LockPin first = KNOWN_LOCK.pin(FIRST_PIN);

    context.runAtTick(
        WORK_TICK,
        () -> lift(player, FIRST_PIN, first.lightest(), first.shearLine() + KNOWN_LOCK.window()));
    context.runAtTick(
        WORK_TICK + 1,
        () -> {
          context.assertTrue(attemptOf(player).overset(), "Overshooting should overset the pin");
          lift(player, FIRST_PIN, first.lightest(), first.shearLine());
          context.assertEquals(
              0, attemptOf(player).pinsSet(), "An overset pin should not set until let go");
          steer(player, new PickControl(FIRST_PIN, 0, 0));
          lift(player, FIRST_PIN, first.lightest(), first.shearLine());
        });
    context.runAtTick(
        CHECK_TICK,
        () -> {
          context.assertFalse(attemptOf(player).overset(), "Dropping tension should free the pin");
          context.assertEquals(
              1, attemptOf(player).pinsSet(), "A freed pin should set on a careful lift");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void droppingTheTensionDropsEverySetPin(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);

    context.runAtTick(
        WORK_TICK,
        () -> {
          lift(player, FIRST_PIN, KNOWN_LOCK.pin(FIRST_PIN).lightest(), 8);
          lift(player, SECOND_PIN, KNOWN_LOCK.pin(SECOND_PIN).lightest(), 10);
          steer(player, new PickControl(SECOND_PIN, 0, 0));
        });
    context.runAtTick(
        CHECK_TICK,
        () -> {
          context.assertEquals(
              0, attemptOf(player).pinsSet(), "Letting the tension go should drop every pin");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void forcingASeizedPinWearsThePickByItsMetalAndTheAttemptCarriesOn(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context, LockMetal.IRON);

    context.runAtTick(WORK_TICK, () -> lift(player, FIRST_PIN, SEIZING_TENSION, 1));
    context.runAtTick(
        WORK_TICK + PuzzleAttempt.TICKS_TO_STRAIN + PuzzleAttempt.TICKS_TO_STRAIN / 2,
        () -> {
          context.assertEquals(
              PickWear.strainOn(PickTier.IRON),
              player.getStackInHand(Hand.MAIN_HAND).getDamage(),
              "Forcing a seized iron pin should cost the iron slip's wear once, then ease");
          context.assertTrue(
              player.currentScreenHandler instanceof LockpickingScreenHandler,
              "A pick with condition left should stay on the screen");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void easingOffBeforeTheStrainPeaksSavesThePick(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);

    context.runAtTick(WORK_TICK, () -> lift(player, FIRST_PIN, SEIZING_TENSION, 1));
    context.runAtTick(
        WORK_TICK + PuzzleAttempt.TICKS_TO_STRAIN - 4,
        () -> {
          context.assertTrue(
              attemptOf(player).strain() > 0, "Forcing a seized pin should build strain");
          steer(player, new PickControl(FIRST_PIN, SEIZING_TENSION, 0));
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              0,
              player.getStackInHand(Hand.MAIN_HAND).getDamage(),
              "Easing off before the strain peaks should cost the pick nothing");
          context.assertEquals(0, attemptOf(player).strain(), "Easing off should let strain go");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void forcingASeizedPinSnapsASpentPick(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);
    final ItemStack pick = player.getStackInHand(Hand.MAIN_HAND);
    pick.setDamage(pick.getMaxDamage() - 1);

    context.runAtTick(WORK_TICK, () -> lift(player, FIRST_PIN, SEIZING_TENSION, 1));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "A pick worn through should end the attempt");
          context.assertFalse(
              player.currentScreenHandler instanceof LockpickingScreenHandler,
              "A pick worn through should close the screen");
          context.assertTrue(
              player.getStackInHand(Hand.MAIN_HAND).isEmpty(),
              "The spent pick itself should be gone");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void liftingASpringyPinCostsNothing(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);

    context.runAtTick(WORK_TICK, () -> lift(player, LAST_PIN, 1, PuzzleDifficulty.LIFT_TOP));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              0,
              player.getStackInHand(Hand.MAIN_HAND).getDamage(),
              "Probing a springy pin should never wear the pick");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void controlQuotedForAnotherScreenIsIgnored(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context);
    final LockPin first = KNOWN_LOCK.pin(FIRST_PIN);

    context.runAtTick(
        WORK_TICK,
        () ->
            PuzzlePicking.steer(
                player,
                new PickControlPayload(
                    player.currentScreenHandler.syncId + 7,
                    new PickControl(FIRST_PIN, first.lightest(), first.shearLine()))));
    context.runAtTick(
        CHECK_TICK,
        () -> {
          context.assertEquals(
              0,
              attemptOf(player).pinsSet(),
              "Control quoting somebody else's screen should move nothing");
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
              player.getStackInHand(Hand.MAIN_HAND).getDamage(),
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
                        KNOWN_LOCK)));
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
  public void disconnectingMidPuzzleCostsNothingAndLeavesNothingBehind(TestContext context) {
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
              player.getStackInHand(Hand.MAIN_HAND).getDamage(),
              "Dropping out is outside the player's control and must never wear the pick");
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
    return knownLockPicker(context, LockMetal.GOLD);
  }

  private static ServerPlayerEntity knownLockPicker(
      final TestContext context, final LockMetal metal) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, metal);
    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(START_TICK + 1, () -> knownLockFor(player));
    return player;
  }

  private static void knownLockFor(final ServerPlayerEntity player) {
    final PuzzleAttempt attempt = attemptOf(player);
    PuzzleAttempts.shared()
        .replace(
            player.getUuid(),
            PuzzleAttempt.starting(
                attempt.lockId(), attempt.world(), attempt.anchor(), attempt.origin(), KNOWN_LOCK));
  }

  private static void solve(final ServerPlayerEntity player, final PickPuzzle puzzle) {
    for (final int pin : puzzle.bindingOrder()) {
      lift(player, pin, puzzle.pin(pin).lightest(), puzzle.pin(pin).shearLine());
    }
  }

  private static void lift(
      final ServerPlayerEntity player, final int pin, final int tension, final int lift) {
    steer(player, new PickControl(pin, tension, 0));
    steer(player, new PickControl(pin, tension, lift));
  }

  private static void steer(final ServerPlayerEntity player, final PickControl control) {
    PuzzlePicking.steer(
        player, new PickControlPayload(player.currentScreenHandler.syncId, control));
  }

  private static PuzzleAttempt attemptOf(final ServerPlayerEntity player) {
    return PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();
  }
}
