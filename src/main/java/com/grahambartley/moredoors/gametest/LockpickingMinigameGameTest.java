package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PickAttempts;
import com.grahambartley.moredoors.lock.PuzzleAttempt;
import com.grahambartley.moredoors.lock.PuzzleAttempts;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import com.grahambartley.moredoors.lock.PuzzlePicking;
import com.grahambartley.moredoors.menu.LockpickingScreenHandler;
import com.grahambartley.moredoors.network.PickPinPayload;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class LockpickingMinigameGameTest implements FabricGameTest {

  private static final String BATCH = "lock-minigame";
  private static final String OFF_BATCH = "lock-minigame-off";
  private static final String SNAPPING_BATCH = "lock-minigame-snapping";
  private static final int TICK_LIMIT = 140;
  private static final int START_TICK = 4;
  private static final int FIRST_SUBMIT_TICK = 10;
  private static final int SUBMIT_SPACING = 6;
  private static final int SETTLED_TICK = 120;
  private static final int PICKS_CARRIED = 2;
  private static final BlockPos STAND = new BlockPos(2, 1, 3);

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
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.IRON);

    context.runAtTick(START_TICK, () -> use(context, player));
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
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.NETHERITE);

    context.runAtTick(START_TICK, () -> use(context, player));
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
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.DIAMOND);

    context.runAtTick(START_TICK, () -> use(context, player));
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
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(START_TICK + 1, () -> submitEverySetPoint(context, player));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertFalse(
              lockOn(context).orElseThrow().locked(),
              "Setting every pin at its own set point should turn the lock");
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "A solved lock should leave no attempt behind");
          context.complete();
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aClientCannotReportASuccessItNeverEarned(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> use(context, player));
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
              lockOn(context).orElseThrow().locked(),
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
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> use(context, player));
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

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSecondSubmissionInTheSameTickIsIgnored(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> use(context, player));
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
  public void closingTheScreenEndsTheAttempt(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(START_TICK + 2, player::closeHandledScreen);
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "Walking away from the screen should end the attempt");
          context.assertTrue(
              lockOn(context).orElseThrow().locked(), "An abandoned lock should stay shut");
          context.complete();
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingTheDoorEndsTheMinigame(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> use(context, player));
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
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> use(context, player));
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
              PICKS_CARRIED - 1,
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
      batchId = OFF_BATCH,
      tickLimit = TICK_LIMIT)
  public void withTheMinigameOffTheTimerRunsInstead(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.DIAMOND);

    context.runAtTick(START_TICK, () -> use(context, player));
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

  private static void lockedDoor(final TestContext context, final LockMetal metal) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, metal, true);
  }

  private static Optional<DoorLock> lockOn(final TestContext context) {
    return DoorLocks.store(context.getWorld())
        .get(context.getAbsolutePos(LockTestSupport.LOWER_HALF));
  }

  private ServerPlayerEntity picker(final TestContext context) {
    context.setBlockState(STAND.down(), Blocks.STONE);
    context.setBlockState(STAND, Blocks.AIR);
    final ConnectedTestPlayer joined = ConnectedTestPlayer.join(context);
    context.addFinalTask(joined::close);
    final ServerPlayerEntity player = joined.player();
    final BlockPos stand = context.getAbsolutePos(STAND);
    player.changeGameMode(GameMode.SURVIVAL);
    player.setNoGravity(true);
    player.refreshPositionAndAngles(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 0f, 0f);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick(), PICKS_CARRIED));
    player.setSneaking(true);
    return player;
  }

  private static void use(final TestContext context, final ServerPlayerEntity player) {
    UseBlockCallback.EVENT
        .invoker()
        .interact(
            player,
            context.getWorld(),
            Hand.MAIN_HAND,
            DoorTestSupport.hitOn(context, LockTestSupport.LOWER_HALF));
  }
}
