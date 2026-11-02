package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.Lockpicks;
import com.grahambartley.moredoors.lock.PickControl;
import com.grahambartley.moredoors.lock.PickPuzzle;
import com.grahambartley.moredoors.lock.PuzzleAttempt;
import com.grahambartley.moredoors.lock.PuzzleAttempts;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import com.grahambartley.moredoors.lock.PuzzlePicking;
import com.grahambartley.moredoors.network.PickControlPayload;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class AdvancementLockGameTest implements FabricGameTest {

  private static final String TIMER_BATCH = "advancement-locks-timer";
  private static final String MINIGAME_BATCH = "advancement-locks-minigame";
  private static final String TEMPLATE = LockTestSupport.DOOR_TEMPLATE;
  private static final int TICK_LIMIT = 80;
  private static final int START_TICK = 4;
  private static final int WORK_TICK = 8;
  private static final int SETTLED_TICK = 50;
  private static final int SWEET_ANGLE = 60;
  private static final int MISSED_ANGLE = 170;
  private static final PickPuzzle KNOWN_LOCK =
      new PickPuzzle(SWEET_ANGLE, new PuzzleDifficulty(5, 20, 10));
  private static final BlockPos BESIDE = KnockTestSupport.BESIDE_THE_DOOR;

  private record Picked(LockMetal metal, List<String> earned) {}

  private static final List<String> PICKING =
      List.of("sweet_spot", "heavy_metal", "nerves_of_steel");

  private static List<Picked> picks() {
    return List.of(
        new Picked(LockMetal.GOLD, List.of("sweet_spot")),
        new Picked(LockMetal.IRON, List.of("sweet_spot", "heavy_metal")),
        new Picked(LockMetal.DIAMOND, List.of("sweet_spot", "nerves_of_steel")));
  }

  @BeforeBatch(batchId = TIMER_BATCH)
  public void pickOnTheTimer(ServerWorld world) {
    MinigameTestSupport.picking(false);
  }

  @AfterBatch(batchId = TIMER_BATCH)
  public void putTheTimerBack(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  @BeforeBatch(batchId = MINIGAME_BATCH)
  public void pickInTheMinigame(ServerWorld world) {
    MinigameTestSupport.picking(true);
  }

  @AfterBatch(batchId = MINIGAME_BATCH)
  public void putTheMinigameBack(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  @CustomTestProvider
  public Collection<TestFunction> aTimerPickCounts() {
    return picks().stream()
        .map(
            picked ->
                new TestFunction(
                    TIMER_BATCH,
                    "advancementlockgametest.timer." + picked.metal().metal(),
                    TEMPLATE,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> {
                      final ServerPlayerEntity player = MinigameTestSupport.picker(context);
                      MinigameTestSupport.lockedDoor(context, picked.metal());
                      context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
                      context.runAtTick(SETTLED_TICK, () -> assertPicked(context, player, picked));
                    }))
        .toList();
  }

  @CustomTestProvider
  public Collection<TestFunction> aMinigamePickCounts() {
    return picks().stream()
        .map(
            picked ->
                new TestFunction(
                    MINIGAME_BATCH,
                    "advancementlockgametest.minigame." + picked.metal().metal(),
                    TEMPLATE,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> {
                      final ServerPlayerEntity player = knownLockPicker(context, picked.metal());
                      context.runAtTick(
                          WORK_TICK, () -> steer(player, new PickControl(SWEET_ANGLE, true)));
                      context.runAtTick(SETTLED_TICK, () -> assertPicked(context, player, picked));
                    }))
        .toList();
  }

  @GameTest(templateName = TEMPLATE, batchId = MINIGAME_BATCH, tickLimit = TICK_LIMIT)
  public void snappingAPickInTheMinigameIsSnapDecision(TestContext context) {
    final ServerPlayerEntity player = knownLockPicker(context, LockMetal.GOLD);
    context.runAtTick(
        START_TICK,
        () -> {
          final ItemStack pick = player.getStackInHand(Hand.MAIN_HAND);
          Lockpicks.setWear(pick, Lockpicks.conditionOf(pick).total() - 1);
        });

    context.runAtTick(WORK_TICK, () -> steer(player, new PickControl(MISSED_ANGLE, true)));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              AdvancementTestSupport.earned(context, player, "snap_decision"),
              "A snapped pick should earn Snap Decision");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = TIMER_BATCH, tickLimit = TICK_LIMIT)
  public void snappingAPickByLettingGoIsSnapDecision(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.DIAMOND);
    final ItemStack pick = player.getStackInHand(Hand.MAIN_HAND);
    Lockpicks.setWear(pick, Lockpicks.conditionOf(pick).total() - 1);

    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(START_TICK + 1, () -> player.setPosition(player.getPos().add(8.0, 0.0, 0.0)));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              AdvancementTestSupport.earned(context, player, "snap_decision"),
              "A timer pick that snaps should count the same");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = TIMER_BATCH, tickLimit = TICK_LIMIT)
  public void tryingToPickNetheriteIsNiceTry(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.NETHERITE);

    MinigameTestSupport.use(context, player);

    context.assertTrue(
        AdvancementTestSupport.earned(context, player, "nice_try"),
        "A refused pick should earn Nice Try");
    context.assertFalse(
        AdvancementTestSupport.earned(context, player, "sweet_spot"),
        "A refused pick picked nothing");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = TIMER_BATCH, tickLimit = TICK_LIMIT)
  public void lockingADoorWithItsKeyIsLockedAndLoaded(TestContext context) {
    final ServerPlayerEntity player = keyHolder(context, false);
    player.setSneaking(true);

    MinigameTestSupport.use(context, player);

    context.assertTrue(
        AdvancementTestSupport.earned(context, player, "locked_and_loaded"),
        "Turning the key should earn Locked And Loaded");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = TIMER_BATCH, tickLimit = TICK_LIMIT)
  public void rattlingADoorWhileCarryingItsKeyIsDidYouTryTheKey(TestContext context) {
    final ServerPlayerEntity player = keyHolder(context, true);

    MinigameTestSupport.use(context, player);

    context.assertTrue(
        AdvancementTestSupport.earned(context, player, "did_you_try_the_key"),
        "Rattling a door with its key in a pocket should earn Did You Try The Key?");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = TIMER_BATCH, tickLimit = TICK_LIMIT)
  public void rattlingADoorWithoutItsKeyEarnsNothing(TestContext context) {
    final ServerPlayerEntity player = keyHolder(context, true);
    player.getInventory().clear();

    MinigameTestSupport.use(context, player);

    context.assertFalse(
        AdvancementTestSupport.earned(context, player, "did_you_try_the_key"),
        "A stranger rattling the door has no key to forget");
    ConnectedTestPlayer.finish(context, player);
  }

  private static ServerPlayerEntity keyHolder(final TestContext context, final boolean locked) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, locked);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BESIDE);
    player.getInventory().insertStack(LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));
    return player;
  }

  private static void assertPicked(
      final TestContext context, final ServerPlayerEntity player, final Picked picked) {
    for (final String advancement : PICKING) {
      context.assertTrue(
          AdvancementTestSupport.earned(context, player, advancement)
              == picked.earned().contains(advancement),
          picked.metal().metal() + " got " + advancement + " wrong");
    }
    ConnectedTestPlayer.finish(context, player);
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

  private static void steer(final ServerPlayerEntity player, final PickControl control) {
    PuzzlePicking.steer(
        player, new PickControlPayload(player.currentScreenHandler.syncId, control));
  }
}
