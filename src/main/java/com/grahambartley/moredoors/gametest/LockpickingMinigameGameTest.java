package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PickAttempts;
import com.grahambartley.moredoors.lock.PickPuzzle;
import com.grahambartley.moredoors.lock.PickTension;
import com.grahambartley.moredoors.lock.PickWear;
import com.grahambartley.moredoors.lock.PinFeel;
import com.grahambartley.moredoors.lock.PuzzleAttempt;
import com.grahambartley.moredoors.lock.PuzzleAttempts;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import com.grahambartley.moredoors.lock.PuzzlePicking;
import com.grahambartley.moredoors.menu.LockpickingScreenHandler;
import com.grahambartley.moredoors.network.PickTensionPayload;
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
  private static final int FIRST_HOLD_TICK = 12;
  private static final int PER_PIN_TICKS = PickTension.TICKS_TO_SET + 6;
  private static final int SETTLED_TICK = 200;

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
          final PuzzleAttempt attempt = attemptOf(player);

          context.assertEquals(
              expected.pins(), attempt.puzzle().pins(), "A diamond lock should have its own pins");
          context.assertEquals(
              expected.tolerance(),
              attempt.puzzle().tolerance(),
              "A diamond lock should have its own tolerance");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void holdingSteadyOnEveryPinTurnsTheLock(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(FIRST_HOLD_TICK, () -> workEveryPin(context, player));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertFalse(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "Holding the pick steady on every pin in turn should turn the lock");
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "A turned lock should leave no attempt behind");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void holdingTheWrongSpotNeverSetsAPin(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(FIRST_HOLD_TICK, () -> tension(player, awayFrom(player), true));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "Leaning on the wrong spot must never turn the lock");
          context.assertEquals(
              0, attemptOf(player).pinsSet(), "Leaning on the wrong spot must never set a pin");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPositionOffTheTrackNeverSetsAPin(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(START_TICK + 1, () -> farFromTheEnds(player));
    context.runAtTick(FIRST_HOLD_TICK, () -> tension(player, Integer.MIN_VALUE, true));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(),
              "A position no pick could reach must never turn the lock");
          context.assertEquals(
              0, attemptOf(player).pinsSet(), "A position no pick could reach must set no pin");
          context.assertEquals(
              0,
              attemptOf(player).tension().position(),
              "A position below the track should be pulled back to its start");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void tensionQuotedForAnotherScreenIsIgnored(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        FIRST_HOLD_TICK,
        () ->
            PuzzlePicking.feel(
                player,
                new PickTensionPayload(
                    player.currentScreenHandler.syncId + 7, setPointOf(player, 0), true)));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              0,
              attemptOf(player).pinsSet(),
              "Tension quoting somebody else's screen should move nothing");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void slidingThePickRestartsTheHold(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(FIRST_HOLD_TICK, () -> tension(player, setPointOf(player, 0), true));
    context.runAtTick(
        FIRST_HOLD_TICK + PickTension.TICKS_TO_SET - 2,
        () -> tension(player, nudgedFrom(setPointOf(player, 0)), true));
    context.runAtTick(
        FIRST_HOLD_TICK + PickTension.TICKS_TO_SET + 1,
        () ->
            context.assertEquals(
                0,
                attemptOf(player).pinsSet(),
                "Sliding the pick should start the hold again rather than carry it over"));
    context.runAtTick(
        FIRST_HOLD_TICK + PickTension.TICKS_TO_SET * 2 - 1,
        () -> {
          context.assertEquals(
              1,
              attemptOf(player).pinsSet(),
              "Holding on after the slide should still set the pin");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void lettingGoOfTheTensionLosesTheHold(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(FIRST_HOLD_TICK, () -> tension(player, setPointOf(player, 0), true));
    context.runAtTick(
        FIRST_HOLD_TICK + PickTension.TICKS_TO_SET - 2,
        () -> tension(player, setPointOf(player, 0), false));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertEquals(
              0,
              attemptOf(player).pinsSet(),
              "A pin should not set itself once the player has let go");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void leaningOnTheWrongSpotWearsThePickAndSnapsItWhenItIsSpent(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);
    final ItemStack pick = player.getStackInHand(Hand.MAIN_HAND);
    pick.setDamage(pick.getMaxDamage() - 1);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(FIRST_HOLD_TICK, () -> tension(player, awayFrom(player), true));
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
  public void aSlipWearsThePickByItsMetalAndTheAttemptCarriesOn(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.IRON);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(FIRST_HOLD_TICK, () -> tension(player, awayFrom(player), true));
    context.runAtTick(
        FIRST_HOLD_TICK + PickTension.TICKS_TO_STRAIN + PickTension.TICKS_TO_STRAIN / 2,
        () -> {
          context.assertEquals(
              PickWear.strainOn(PickTier.IRON),
              player.getStackInHand(Hand.MAIN_HAND).getDamage(),
              "One slip on an iron lock should cost the iron slip's wear once, then ease");
          context.assertTrue(
              player.currentScreenHandler instanceof LockpickingScreenHandler,
              "A pick with condition left should stay on the screen");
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
                        new PickPuzzle(List.of(20, 50), 5))));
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

  private void workEveryPin(final TestContext context, final ServerPlayerEntity player) {
    final PuzzleAttempt attempt = attemptOf(player);
    for (int pin = 0; pin < attempt.puzzle().pins(); pin++) {
      final int setPoint = attempt.puzzle().setPoints().get(pin);
      context.runAtTick(
          context.getTick() + (long) pin * PER_PIN_TICKS, () -> tension(player, setPoint, true));
    }
  }

  private static PuzzleAttempt attemptOf(final ServerPlayerEntity player) {
    return PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();
  }

  private static void farFromTheEnds(final ServerPlayerEntity player) {
    final PuzzleAttempt attempt = attemptOf(player);
    PuzzleAttempts.shared()
        .replace(
            player.getUuid(),
            new PuzzleAttempt(
                attempt.lockId(),
                attempt.world(),
                attempt.anchor(),
                attempt.origin(),
                new PickPuzzle(List.of(50, 55, 60), attempt.puzzle().tolerance()),
                0,
                attempt.tension()));
  }

  private static int nudgedFrom(final int setPoint) {
    return setPoint < PuzzleDifficulty.TRACK_LENGTH ? setPoint + 1 : setPoint - 1;
  }

  private static int setPointOf(final ServerPlayerEntity player, final int pin) {
    return attemptOf(player).puzzle().setPoints().get(pin);
  }

  private static int awayFrom(final ServerPlayerEntity player) {
    final PuzzleAttempt attempt = attemptOf(player);
    final int setPoint = attempt.puzzle().setPoints().get(attempt.pinsSet());
    final int reach = (int) Math.ceil(attempt.puzzle().tolerance() * PinFeel.WARM_REACH) + 2;
    return setPoint + reach <= PuzzleDifficulty.TRACK_LENGTH ? setPoint + reach : setPoint - reach;
  }

  private static void tension(
      final ServerPlayerEntity player, final int position, final boolean held) {
    PuzzlePicking.feel(
        player, new PickTensionPayload(player.currentScreenHandler.syncId, position, held));
  }
}
