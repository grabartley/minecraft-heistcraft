package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PickControl;
import com.grahambartley.moredoors.lock.PickPuzzle;
import com.grahambartley.moredoors.lock.PuzzleAttempt;
import com.grahambartley.moredoors.lock.PuzzleAttempts;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import com.grahambartley.moredoors.lock.PuzzlePicking;
import com.grahambartley.moredoors.network.PickControlPayload;
import com.grahambartley.moredoors.sound.KitSoundEvents;
import com.grahambartley.moredoors.vault.kit.VaultKit;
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

public final class VaultKitPickingGameTest implements FabricGameTest {

  private static final String BATCH = "vault-kit-picking";
  private static final String TEMPLATE = LockTestSupport.DOOR_TEMPLATE;
  private static final int LIMIT = 80;
  private static final int START_TICK = 4;
  private static final int FAR_ANGLE = 170;
  private static final int NEARER_ANGLE = 120;
  private static final int SWEET_ANGLE = 60;
  private static final BlockPos BYSTANDER = new BlockPos(3, 1, 3);
  private static final PickPuzzle KNOWN_LOCK =
      new PickPuzzle(SWEET_ANGLE, new PuzzleDifficulty(5, 20, 10));

  @BeforeBatch(batchId = BATCH)
  public void openTheMinigame(ServerWorld world) {
    MinigameTestSupport.picking(true);
  }

  @AfterBatch(batchId = BATCH)
  public void putTheConfigBack(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  private static long clicksHeardBy(final ConnectedTestPlayer listener) {
    return listener.receivedSounds().stream()
        .filter(sound -> sound.sound().equals(KitSoundEvents.STETHOSCOPE_CLICK.getId()))
        .count();
  }

  private static void knowTheLock(final ServerPlayerEntity player) {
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

  private static void moveThePick(final ServerPlayerEntity player, final int angle) {
    PuzzlePicking.steer(
        player,
        new PickControlPayload(player.currentScreenHandler.syncId, new PickControl(angle, false)));
  }

  private static ConnectedTestPlayer pickerAtTheDoor(final TestContext context) {
    final ConnectedTestPlayer picker = MinigameTestSupport.joinAt(context);
    MinigameTestSupport.readyToPick(context, picker.player());
    MinigameTestSupport.lockedDoor(context, LockMetal.GOLD);
    context.runAtTick(START_TICK, () -> MinigameTestSupport.use(context, picker.player()));
    context.runAtTick(START_TICK + 1, () -> knowTheLock(picker.player()));
    return picker;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theServerClicksOnlyForThePickerWhenThePickMovesNearer(TestContext context) {
    final ConnectedTestPlayer picker = pickerAtTheDoor(context);
    final ServerPlayerEntity player = picker.player();
    player.setStackInHand(Hand.OFF_HAND, new ItemStack(VaultKit.stethoscope()));
    final ConnectedTestPlayer bystander = KnockTestSupport.listener(context, BYSTANDER);
    bystander.player().setStackInHand(Hand.OFF_HAND, new ItemStack(VaultKit.stethoscope()));

    context.runAtTick(10, () -> moveThePick(player, FAR_ANGLE));
    context.runAtTick(
        16,
        () -> {
          context.assertTrue(clicksHeardBy(picker) == 0, "Moving away should stay silent");
          moveThePick(player, NEARER_ANGLE);
        });
    context.runAtTick(
        22,
        () -> {
          context.assertTrue(clicksHeardBy(picker) == 1, "Moving nearer should click once");
          moveThePick(player, FAR_ANGLE);
        });
    context.runAtTick(
        28,
        () -> {
          context.assertTrue(clicksHeardBy(picker) == 1, "Moving away again should stay silent");
          context.assertTrue(clicksHeardBy(bystander) == 0, "Nobody else should hear the click");
          PuzzleAttempts.shared().close(player.getUuid());
          player.closeHandledScreen();
          bystander.close();
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void noStethoscopeInTheOffHandMeansNoClick(TestContext context) {
    final ConnectedTestPlayer picker = pickerAtTheDoor(context);
    final ServerPlayerEntity player = picker.player();

    context.runAtTick(10, () -> moveThePick(player, FAR_ANGLE));
    context.runAtTick(16, () -> moveThePick(player, NEARER_ANGLE));
    context.runAtTick(
        22,
        () -> {
          context.assertTrue(clicksHeardBy(picker) == 0, "Bare ears should hear nothing");
          PuzzleAttempts.shared().close(player.getUuid());
          player.closeHandledScreen();
          ConnectedTestPlayer.finish(context, player);
        });
  }
}
