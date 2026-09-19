package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PickAttempts;
import com.grahambartley.moredoors.lock.Pickers;
import com.grahambartley.moredoors.lock.PickingBroadcaster;
import com.grahambartley.moredoors.lock.PuzzleAttempts;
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

public final class PickingVisibilityGameTest implements FabricGameTest {

  private static final String TIMED_BATCH = "picking-visibility-timed";
  private static final String MINIGAME_BATCH = "picking-visibility-minigame";
  private static final int TICK_LIMIT = 80;
  private static final int START_TICK = 4;
  private static final int SETTLED_TICK = 40;
  private static final BlockPos STAND = new BlockPos(2, 1, 3);
  private static final double FAR_AWAY = 8.0;

  @BeforeBatch(batchId = TIMED_BATCH)
  public void runTheTimerRatherThanTheMinigame(ServerWorld world) {
    MinigameTestSupport.picking(false, 0.0f);
  }

  @AfterBatch(batchId = TIMED_BATCH)
  public void putTheTimedConfigBack(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  @BeforeBatch(batchId = MINIGAME_BATCH)
  public void openTheMinigame(ServerWorld world) {
    MinigameTestSupport.picking(true, 0.0f);
  }

  @AfterBatch(batchId = MINIGAME_BATCH)
  public void putTheMinigameConfigBack(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = TIMED_BATCH,
      tickLimit = TICK_LIMIT)
  public void aTimedAttemptPutsThePlayerOnThePickingRoster(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.DIAMOND);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        START_TICK + 1,
        () -> {
          context.assertTrue(
              Pickers.current().contains(player.getUuid()),
              "A player working a lock should be on the roster every client is sent");
          context.assertTrue(
              PickingBroadcaster.payloadFor(Pickers.current()).pickers().contains(player.getUuid()),
              "The payload other clients receive should name the picker");
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = TIMED_BATCH,
      tickLimit = TICK_LIMIT)
  public void theRosterClearsWhenTheLockTurns(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.GOLD);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertTrue(
              PickAttempts.shared().of(player.getUuid()).isEmpty(),
              "The attempt should have finished by now");
          context.assertFalse(
              Pickers.current().contains(player.getUuid()),
              "A picked lock should take the player off the roster");
          context.complete();
        });
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = TIMED_BATCH,
      tickLimit = TICK_LIMIT)
  public void theRosterClearsWhenThePlayerWalksAway(TestContext context) {
    endsTheRoster(context, player -> player.setPosition(player.getPos().add(FAR_AWAY, 0, 0)));
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = TIMED_BATCH,
      tickLimit = TICK_LIMIT)
  public void theRosterClearsWhenThePickIsPutAway(TestContext context) {
    endsTheRoster(context, player -> player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY));
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = TIMED_BATCH,
      tickLimit = TICK_LIMIT)
  public void theRosterClearsWhenTheDoorIsBrokenAway(TestContext context) {
    endsTheRoster(
        context,
        player ->
            context
                .getWorld()
                .breakBlock(context.getAbsolutePos(LockTestSupport.LOWER_HALF), false));
  }

  @GameTest(
      templateName = LockTestSupport.DOOR_TEMPLATE,
      batchId = MINIGAME_BATCH,
      tickLimit = TICK_LIMIT)
  public void aPlayerInTheMinigameIsOnTheRosterToo(TestContext context) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.IRON);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(
        START_TICK + 1,
        () -> {
          context.assertTrue(
              PuzzleAttempts.shared().of(player.getUuid()).isPresent(),
              "The minigame should be open before the roster is read");
          context.assertTrue(
              Pickers.current().contains(player.getUuid()),
              "Observers should see the pose while the minigame is open");
        });
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          player.closeHandledScreen();
          context.assertFalse(
              Pickers.current().contains(player.getUuid()),
              "Closing the minigame should take the player off the roster");
          context.complete();
        });
  }

  private void endsTheRoster(final TestContext context, final Interruption interruption) {
    final ServerPlayerEntity player = picker(context);
    lockedDoor(context, LockMetal.DIAMOND);

    context.runAtTick(START_TICK, () -> use(context, player));
    context.runAtTick(START_TICK + 1, () -> interruption.apply(player));
    context.runAtTick(
        SETTLED_TICK,
        () -> {
          context.assertFalse(
              Pickers.current().contains(player.getUuid()),
              "An interrupted attempt should leave nobody posed");
          context.complete();
        });
  }

  private static void lockedDoor(final TestContext context, final LockMetal metal) {
    LockTestSupport.placeVanillaDoor(context, LockTestSupport.LOWER_HALF);
    LockTestSupport.fit(context, LockTestSupport.LOWER_HALF, metal, true);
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
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick(), 2));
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

  @FunctionalInterface
  private interface Interruption {
    void apply(ServerPlayerEntity player);
  }
}
