package com.grahambartley.moredoors.gametest.vault;

import com.grahambartley.moredoors.gametest.ConnectedTestPlayer;
import com.grahambartley.moredoors.gametest.lock.LockTestSupport;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.pick.PuzzleAttempts;
import com.grahambartley.moredoors.vault.VaultType;
import com.grahambartley.moredoors.vault.loot.BoxLock;
import com.grahambartley.moredoors.vault.loot.DepositBoxBlock;
import com.grahambartley.moredoors.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.moredoors.vault.loot.DepositBoxKind;
import com.grahambartley.moredoors.vault.loot.DepositBoxes;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class BoxPickingGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-box-picking";
  private static final int LIMIT = 120;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultType.WAYSTATION, LockMetal.GOLD);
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

    box.spring();
    VaultLootSupport.use(context, player, BOX);

    context.assertTrue(lockOn(context) == BoxLock.NONE, "A picked lock comes off the box");
    context.assertTrue(VaultLootSupport.isViewing(player), "A picked box should open");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void withPickingOffABoxIgnoresItsLockAndRollsNone(TestContext context) {
    final VaultTestRig rig = rig(context);
    lockedBox(context);
    final ServerPlayerEntity player = survivor(context);
    LockTestSupport.withLockConfig(
        locks -> locks.withLockpickingEnabled(false),
        () -> {
          VaultLootSupport.use(context, player, BOX);
          context.assertTrue(
              VaultLootSupport.isViewing(player), "With picking off a box lock is ignored");
          player.closeHandledScreen();
          VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
          DepositBoxes.block()
              .found(
                  context.getWorld(),
                  rig.site(),
                  context.getAbsolutePos(BOX),
                  context.getBlockState(BOX));
          context.assertTrue(lockOn(context) == BoxLock.NONE, "With picking off no lock is rolled");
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
