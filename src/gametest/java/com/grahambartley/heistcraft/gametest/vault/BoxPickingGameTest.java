package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.config.PickingConfig;
import com.grahambartley.heistcraft.gametest.AdvancementTestSupport;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.pick.PickAttempts;
import com.grahambartley.heistcraft.lock.pick.PuzzleAttempts;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.loot.BoxLock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.DepositBoxes;
import com.grahambartley.heistcraft.vault.site.HeistClock;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class BoxPickingGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-box-picking";
  private static final int LIMIT = 120;
  private static final String TIMER_BATCH = "vault-box-picking-timer";
  private static final int START_TICK = 2;
  private static final int SETTLE_TICKS = 10;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);

  @BeforeBatch(batchId = TIMER_BATCH)
  public void pickOnATimer(ServerWorld world) {
    PickAttempts.shared().clear();
    LockTestSupport.applyLockConfig(
        locks ->
            locks.withPicking(
                locks
                    .picking()
                    .withDurations(LockTestSupport.FAST_PICKS)
                    .withMinigameEnabled(false)));
  }

  @AfterBatch(batchId = TIMER_BATCH)
  public void pickWithTheMinigameAgain(ServerWorld world) {
    PickAttempts.shared().clear();
    LockTestSupport.applyLockConfig(locks -> locks.withPicking(PickingConfig.DEFAULT));
  }

  @GameTest(templateName = TEMPLATE, batchId = TIMER_BATCH, tickLimit = LIMIT)
  public void aFinishedPickTakesThePadlockOffAndCountsAsPicked(TestContext context) {
    final VaultTestRig rig = rig(context);
    lockedBox(context);
    final ServerPlayerEntity player = survivor(context);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));

    context.runAtTick(START_TICK, () -> VaultLootSupport.use(context, player, BOX));
    context.runAtTick(
        START_TICK + 1,
        () ->
            context.assertTrue(
                rig.site().run().clocks().isEmpty(), "Putting a pick in a lock starts nothing"));
    context.runAtTick(
        START_TICK + LockTestSupport.FAST_PICKS.ticksFor(PickTier.GOLD) + SETTLE_TICKS,
        () -> {
          context.assertTrue(lockOn(context) == BoxLock.NONE, "A finished pick removes the lock");
          context.assertTrue(
              AdvancementTestSupport.earned(context, player, "sweet_spot"),
              "Picking a box counts as picking a lock");
          context.assertTrue(
              rig.site().run().clockOf(player.getUuid()).filter(HeistClock::running).isPresent(),
              "Picking a lock should start the heist clock");
          VaultLootSupport.use(context, player, BOX);
          context.assertTrue(VaultLootSupport.isViewing(player), "A picked box opens");
          rig.finish(player);
        });
  }

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity survivor(final TestContext context) {
    return ConnectedTestPlayer.join(context)
        .inSurvival()
        .standingAt(context, new BlockPos(5, 1, 7))
        .player();
  }

  private static DepositBoxBlockEntity lockedBox(final TestContext context) {
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    context.setBlockState(BOX, context.getBlockState(BOX).with(DepositBoxBlock.LOCK, BoxLock.GOLD));
    return VaultLootSupport.box(context, BOX);
  }

  private static BoxLock lockOn(final TestContext context) {
    return context.getBlockState(BOX).get(DepositBoxBlock.LOCK);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aLockedBoxStaysShutWithoutAPick(TestContext context) {
    final VaultTestRig rig = rig(context);
    lockedBox(context);
    final ServerPlayerEntity player = survivor(context);

    VaultLootSupport.use(context, player, BOX);

    context.assertFalse(VaultLootSupport.isViewing(player), "A locked box should not open");
    context.assertTrue(lockOn(context) == BoxLock.GOLD, "The lock should stay on the box");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPickStartsWorkingTheBoxLock(TestContext context) {
    final VaultTestRig rig = rig(context);
    lockedBox(context);
    final ServerPlayerEntity player = survivor(context);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));

    VaultLootSupport.use(context, player, BOX);

    context.assertTrue(
        PuzzleAttempts.shared().isPickingAt(player.getUuid(), context.getAbsolutePos(BOX)),
        "Using a pick on a locked box should start picking it");
    context.assertFalse(VaultLootSupport.isViewing(player), "Picking comes before opening");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSprungLockLetsTheBoxOpen(TestContext context) {
    final VaultTestRig rig = rig(context);
    final DepositBoxBlockEntity box = lockedBox(context);
    final ServerPlayerEntity player = survivor(context);

    box.spring(player);
    VaultLootSupport.use(context, player, BOX);

    context.assertTrue(lockOn(context) == BoxLock.NONE, "A picked lock comes off the box");
    context.assertTrue(VaultLootSupport.isViewing(player), "A picked box should open");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void withPickingOffABoxIgnoresItsLockAndRollsNone(TestContext context) {
    boxLocksSwitchedOff(context, locks -> locks.withLockpickingEnabled(false));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void withLocksOffABoxIgnoresItsLockAndRollsNone(TestContext context) {
    boxLocksSwitchedOff(context, locks -> locks.withLocksEnabled(false));
  }

  private static void boxLocksSwitchedOff(
      final TestContext context, final UnaryOperator<LockConfig> change) {
    final VaultTestRig rig = rig(context);
    lockedBox(context);
    final ServerPlayerEntity player = survivor(context);
    LockTestSupport.withLockConfig(
        change,
        () -> {
          VaultLootSupport.use(context, player, BOX);
          context.assertTrue(
              VaultLootSupport.isViewing(player), "With box locks off a box lock is ignored");
          player.closeHandledScreen();
          DepositBoxes.block()
              .found(
                  context.getWorld(),
                  rig.site(),
                  context.getAbsolutePos(BOX),
                  context.getBlockState(BOX));
          context.assertTrue(
              lockOn(context) == BoxLock.NONE, "With box locks off a box is left with no lock");
        });
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aFoundTopPrizeAndBonusBoxAreAlwaysLocked(TestContext context) {
    final VaultTestRig rig = rig(context);
    for (final DepositBoxKind kind :
        new DepositBoxKind[] {DepositBoxKind.TOP, DepositBoxKind.BONUS}) {
      VaultLootSupport.place(context, BOX, kind);
      final BlockState state = context.getBlockState(BOX);
      DepositBoxes.block()
          .found(context.getWorld(), rig.site(), context.getAbsolutePos(BOX), state);
      context.assertTrue(lockOn(context) != BoxLock.NONE, kind + " should always roll a lock");
    }
    rig.finish();
  }
}
