package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.LockpickItem;
import com.grahambartley.moredoors.lock.Lockpicks;
import com.grahambartley.moredoors.lock.PickControl;
import com.grahambartley.moredoors.lock.PickPuzzle;
import com.grahambartley.moredoors.lock.PickWear;
import com.grahambartley.moredoors.lock.PuzzleAttempt;
import com.grahambartley.moredoors.lock.PuzzleAttempts;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import com.grahambartley.moredoors.lock.PuzzlePicking;
import com.grahambartley.moredoors.network.PickControlPayload;
import com.grahambartley.moredoors.vault.loot.VaultItems;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;

public final class PickRatingGameTest implements FabricGameTest {

  private static final String BATCH = "lock-pick-rating";
  private static final int TICK_LIMIT = 220;
  private static final int START_TICK = 4;
  private static final int KNOWN_TICK = 5;
  private static final int FORCED_TICK = 7;
  private static final int LET_GO_TICK = 12;
  private static final int RESTED_TICK = 20;
  private static final int OPENED_TICK = 40;
  private static final int PRESS_TICKS = 5;
  private static final int PAUSE_TICKS = 25;
  private static final int PRESSES_TO_SLIP = 4;
  private static final int SWEET_ANGLE = 60;
  private static final int MISSED_ANGLE = 170;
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

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aMasterPickPlaysADiamondLockAtItsOwnNumbers(TestContext context) {
    assertPlaysAt(context, LockItems.masterPick(), PuzzleDifficulty.of(PickTier.DIAMOND));
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSteelPickIsOneTierUnderADiamondLock(TestContext context) {
    assertPlaysAt(
        context, LockItems.steelPick(), PuzzleDifficulty.of(PickTier.DIAMOND, PickTier.IRON));
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlainLockpickIsFarUnderADiamondLock(TestContext context) {
    assertPlaysAt(
        context, LockItems.lockpick(), PuzzleDifficulty.of(PickTier.DIAMOND, PickTier.COPPER));
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aWhisperPickIsRatedForDiamond(TestContext context) {
    assertPlaysAt(context, VaultItems.whisperPick(), PuzzleDifficulty.of(PickTier.DIAMOND));
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void swappingToALowerRatedPickEndsTheAttempt(TestContext context) {
    final ServerPlayerEntity player = picker(context, LockItems.masterPick());
    context.runAtTick(
        KNOWN_TICK,
        () -> player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick())));
    context.runAtTick(
        FORCED_TICK,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "A master's numbers must not carry over to a cheaper pick");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void shortPressesWithLongPausesStillAddUpToASlip(TestContext context) {
    final ServerPlayerEntity player = knownPicker(context, LockItems.steelPick());
    for (int press = 0; press < PRESSES_TO_SLIP; press++) {
      final int pressed = FORCED_TICK + press * (PRESS_TICKS + PAUSE_TICKS);
      context.runAtTick(pressed, () -> steer(player, new PickControl(MISSED_ANGLE, true)));
      context.runAtTick(
          pressed + PRESS_TICKS, () -> steer(player, new PickControl(MISSED_ANGLE, false)));
    }
    context.runAtTick(
        FORCED_TICK + PRESS_TICKS + PAUSE_TICKS - 1,
        () -> {
          context.assertTrue(attemptOf(player).turn() == 0, "The lock should have sprung back");
          context.assertTrue(attemptOf(player).strain() > 0, "A long pause should keep the strain");
        });
    context.runAtTick(
        FORCED_TICK + PRESSES_TO_SLIP * (PRESS_TICKS + PAUSE_TICKS),
        () -> {
          context.assertTrue(
              player.getStackInHand(Hand.MAIN_HAND).isEmpty(),
              "Enough short presses should break the pick");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPickForcedThenOpenedComesAwayWorn(TestContext context) {
    final ServerPlayerEntity player = knownPicker(context, LockItems.lockpick());
    final AtomicInteger strain = forceThenRest(context, player);
    context.runAtTick(RESTED_TICK + 1, () -> steer(player, new PickControl(SWEET_ANGLE, true)));
    context.runAtTick(
        OPENED_TICK,
        () -> {
          context.assertFalse(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(), "The lock should open");
          context.assertEquals(
              PickWear.leftOver(
                  strain.get(),
                  KNOWN_DIFFICULTY.ticksToSnap(),
                  Lockpicks.conditionOf(new ItemStack(LockItems.lockpick()))),
              Lockpicks.wearOf(player.getStackInHand(Hand.MAIN_HAND)),
              "Strain left on opening should become wear");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSpentPickCanSnapOnTheWayOutOfAnOpenedLock(TestContext context) {
    final ServerPlayerEntity player = knownPicker(context, LockItems.lockpick());
    context.runAtTick(
        KNOWN_TICK + 1,
        () -> {
          final ItemStack pick = player.getStackInHand(Hand.MAIN_HAND);
          Lockpicks.setWear(pick, Lockpicks.conditionOf(pick).total() - 1);
        });
    forceThenRest(context, player);
    context.runAtTick(RESTED_TICK + 1, () -> steer(player, new PickControl(SWEET_ANGLE, true)));
    context.runAtTick(
        OPENED_TICK,
        () -> {
          context.assertFalse(
              MinigameTestSupport.lockOn(context).orElseThrow().locked(), "The lock should open");
          context.assertTrue(
              player.getStackInHand(Hand.MAIN_HAND).isEmpty(), "The spent pick should snap");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void givingUpPaysItsCostAndTheLeftoverStrain(TestContext context) {
    final ServerPlayerEntity player = knownPicker(context, LockItems.lockpick());
    final AtomicInteger strain = forceThenRest(context, player);
    context.runAtTick(
        RESTED_TICK + 1,
        () -> {
          player.closeHandledScreen();
          context.assertEquals(
              PickWear.LETTING_GO
                  + PickWear.leftOver(
                      strain.get(),
                      KNOWN_DIFFICULTY.ticksToSnap(),
                      Lockpicks.conditionOf(new ItemStack(LockItems.lockpick()))),
              Lockpicks.wearOf(player.getStackInHand(Hand.MAIN_HAND)),
              "Giving up should cost both");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void disconnectingTurnsLeftoverStrainIntoWearBeforeThePlayerIsSaved(TestContext context) {
    final ServerPlayerEntity player = knownPicker(context, LockItems.lockpick());
    final AtomicInteger strain = forceThenRest(context, player);
    context.runAtTick(
        RESTED_TICK + 1,
        () -> {
          ServerPlayConnectionEvents.DISCONNECT
              .invoker()
              .onPlayDisconnect(player.networkHandler, context.getWorld().getServer());
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isEmpty(),
              "Leaving should end the attempt");
          context.assertEquals(
              PickWear.leftOver(
                  strain.get(),
                  KNOWN_DIFFICULTY.ticksToSnap(),
                  Lockpicks.conditionOf(new ItemStack(LockItems.lockpick()))),
              Lockpicks.wearOf(player.getStackInHand(Hand.MAIN_HAND)),
              "Leaving should turn strain into wear and charge nothing more");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aOneUseItemCanEaseStrainMidAttempt(TestContext context) {
    final ServerPlayerEntity player = knownPicker(context, LockItems.lockpick());
    final AtomicInteger strain = forceThenRest(context, player);
    context.runAtTick(
        RESTED_TICK + 1,
        () -> {
          context.assertTrue(PuzzlePicking.easeStrain(player, 1), "There is strain to ease");
          context.assertEquals(
              strain.get() - 1, attemptOf(player).strain(), "One point should come off");
          PuzzleAttempts.shared().close(player.getUuid());
          context.assertFalse(
              PuzzlePicking.easeStrain(player, 1), "Nothing to ease with no attempt open");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  private static void assertPlaysAt(
      final TestContext context, final LockpickItem pick, final PuzzleDifficulty expected) {
    final ServerPlayerEntity player = picker(context, pick);
    context.runAtTick(
        KNOWN_TICK,
        () -> {
          context.assertTrue(
              expected.equals(attemptOf(player).puzzle().difficulty()),
              pick + " should play at " + expected);
          ConnectedTestPlayer.finish(context, player);
        });
  }

  private static ServerPlayerEntity picker(final TestContext context, final LockpickItem pick) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(pick));
    MinigameTestSupport.lockedDoor(context, LockMetal.DIAMOND);
    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    return player;
  }

  private static ServerPlayerEntity knownPicker(
      final TestContext context, final LockpickItem pick) {
    final ServerPlayerEntity player = picker(context, pick);
    context.runAtTick(KNOWN_TICK, () -> knowTheLock(player));
    return player;
  }

  private static AtomicInteger forceThenRest(
      final TestContext context, final ServerPlayerEntity player) {
    final AtomicInteger strain = new AtomicInteger();
    context.runAtTick(FORCED_TICK, () -> steer(player, new PickControl(MISSED_ANGLE, true)));
    context.runAtTick(LET_GO_TICK, () -> steer(player, new PickControl(SWEET_ANGLE, false)));
    context.runAtTick(RESTED_TICK, () -> strain.set(attemptOf(player).strain()));
    return strain;
  }

  private static void knowTheLock(final ServerPlayerEntity player) {
    final PuzzleAttempt attempt = attemptOf(player);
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

  private static void steer(final ServerPlayerEntity player, final PickControl control) {
    PuzzlePicking.steer(
        player, new PickControlPayload(player.currentScreenHandler.syncId, control));
  }

  private static PuzzleAttempt attemptOf(final ServerPlayerEntity player) {
    return PuzzleAttempts.shared().of(player.getUuid()).orElseThrow();
  }
}
