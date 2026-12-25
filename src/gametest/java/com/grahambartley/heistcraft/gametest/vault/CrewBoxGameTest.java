package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.config.PickingConfig;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.crew.CrewTestSupport;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.pick.PickAttempts;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.loot.BoxLock;
import com.grahambartley.heistcraft.vault.loot.CrewTake;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.VaultLootRoll;
import com.grahambartley.heistcraft.vault.twin.TwinKeyholeBlock;
import com.grahambartley.heistcraft.vault.twin.TwinKeyholeUse;
import com.grahambartley.heistcraft.vault.twin.TwinKeyholes;
import com.grahambartley.heistcraft.vault.twin.TwinTurn;
import java.util.List;
import java.util.Set;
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
import net.minecraft.world.GameMode;

public final class CrewBoxGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-crew-box";
  private static final String PICK_BATCH = "vault-crew-box-picking";
  private static final int LIMIT = 120;
  private static final BlockPos BOX = new BlockPos(4, 1, 7);
  private static final BlockPos LEFT = new BlockPos(1, 2, 7);
  private static final BlockPos RIGHT = new BlockPos(7, 2, 7);
  private static final BlockPos STAND = new BlockPos(4, 1, 6);

  @BeforeBatch(batchId = PICK_BATCH)
  public void pickOnATimer(final ServerWorld world) {
    PickAttempts.shared().clear();
    LockTestSupport.applyLockConfig(
        locks ->
            locks.withPicking(
                locks
                    .picking()
                    .withDurations(LockTestSupport.FAST_PICKS)
                    .withMinigameEnabled(false)));
  }

  @AfterBatch(batchId = PICK_BATCH)
  public void pickWithTheMinigameAgain(final ServerWorld world) {
    PickAttempts.shared().clear();
    LockTestSupport.applyLockConfig(locks -> locks.withPicking(PickingConfig.DEFAULT));
  }

  private static VaultTestRig rig(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    VaultLootSupport.place(context, BOX, DepositBoxKind.CREW);
    context.setBlockState(BOX, context.getBlockState(BOX).with(DepositBoxBlock.LOCK, BoxLock.TWIN));
    context.setBlockState(LEFT, TwinKeyholes.block());
    context.setBlockState(RIGHT, TwinKeyholes.block());
    return rig;
  }

  private static ConnectedTestPlayer survivor(final TestContext context) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, STAND);
  }

  private static boolean isLocked(final TestContext context) {
    return context.getBlockState(BOX).get(DepositBoxBlock.LOCK) == BoxLock.TWIN;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void twoPlayersTurningTogetherOpenTheBox(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity first = survivor(context).player();
    final ServerPlayerEntity second = survivor(context).player();
    VaultLootSupport.use(context, first, BOX);
    context.assertFalse(VaultLootSupport.isViewing(first), "The crew box starts locked");
    VaultLootSupport.use(context, first, LEFT);
    context.assertTrue(isLocked(context), "One keyhole is not enough");
    context.waitAndRun(
        TwinTurn.WINDOW_TICKS,
        () -> {
          VaultLootSupport.use(context, second, RIGHT);
          context.assertFalse(isLocked(context), "A second hand within 20 ticks opens the box");
          VaultLootSupport.use(context, second, BOX);
          context.assertTrue(VaultLootSupport.isViewing(second), "The open box can be looted");
          second.closeHandledScreen();
          rig.finish(first, second);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theCrewBoxPaysThoseWhoOpenedItAndNoStranger(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity first = survivor(context).player();
    final ServerPlayerEntity second = survivor(context).player();
    final ConnectedTestPlayer stranger = survivor(context);
    VaultLootSupport.use(context, first, LEFT);
    VaultLootSupport.use(context, second, RIGHT);
    VaultLootSupport.use(context, stranger.player(), BOX);
    context.assertFalse(
        VaultLootSupport.isViewing(stranger.player()), "A stranger should not open the box");
    context.assertTrue(
        stranger.receivedMessageKeys().contains("heistcraft.deposit_box.nothing_for_you"),
        "The stranger should be told why");
    for (final ServerPlayerEntity hand : List.of(first, second)) {
      VaultLootSupport.use(context, hand, BOX);
      context.assertTrue(
          VaultLootSupport.isViewing(hand), "Both who turned a keyhole should be paid");
      hand.closeHandledScreen();
    }
    context.assertTrue(
        rig.site().run().teamOf(first.getUuid()).equals(Set.of(first.getUuid(), second.getUuid())),
        "Turning the keyholes together should make them a crew for the run");
    rig.finish(first, second, stranger.player());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCreativePlayerCannotSpendTheCrewBox(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final DepositBoxBlockEntity box = VaultLootSupport.box(context, BOX);
    final ServerPlayerEntity builder = survivor(context).player();
    final ServerPlayerEntity visitor = survivor(context).player();
    final ServerPlayerEntity first = survivor(context).player();
    final ServerPlayerEntity second = survivor(context).player();
    builder.changeGameMode(GameMode.CREATIVE);
    visitor.changeGameMode(GameMode.CREATIVE);
    opensTheBox(context, builder);
    VaultLootSupport.use(context, first, LEFT);
    VaultLootSupport.use(context, second, RIGHT);
    opensTheBox(context, visitor);
    context.assertFalse(box.isTeamRolled(), "Creative players should not start the crew's rolls");
    opensTheBox(context, first);
    opensTheBox(context, second);
    context.assertTrue(box.isTeamRolled(), "The crew's rolls are spent once the crew opens it");
    rig.finish(builder, visitor, first, second);
  }

  private static void opensTheBox(final TestContext context, final ServerPlayerEntity player) {
    VaultLootSupport.use(context, player, BOX);
    context.assertTrue(VaultLootSupport.isViewing(player), "The box should open for this player");
    player.closeHandledScreen();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void onePlayerCannotTurnBothKeyholes(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ConnectedTestPlayer alone = survivor(context);
    VaultLootSupport.use(context, alone.player(), LEFT);
    VaultLootSupport.use(context, alone.player(), RIGHT);
    context.assertTrue(isLocked(context), "One player's two turns should not open the box");
    context.assertTrue(
        alone.receivedMessageKeys().contains(TwinKeyholeUse.SAME_HAND_KEY),
        "The player should be told it takes two");
    rig.finish(alone.player());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aKeyholeSpringsBackWhenNobodyTurnsTheOther(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity first = survivor(context).player();
    final ServerPlayerEntity second = survivor(context).player();
    VaultLootSupport.use(context, first, LEFT);
    context.assertTrue(
        context.getBlockState(LEFT).get(TwinKeyholeBlock.TURNED), "The keyhole should turn");
    TestWaits.when(
        context,
        TwinTurn.WINDOW_TICKS + 5,
        () -> !context.getBlockState(LEFT).get(TwinKeyholeBlock.TURNED),
        "The keyhole should spring back",
        () -> {
          VaultLootSupport.use(context, second, RIGHT);
          context.assertTrue(isLocked(context), "A late second turn should not open the box");
          rig.finish(first, second);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void openingRollsOneFullShareForEachCrewmateInside(final TestContext context) {
    final VaultTestRig rig = rig(context);
    context.setBlockState(BOX, context.getBlockState(BOX).with(DepositBoxBlock.LOCK, BoxLock.NONE));
    final DepositBoxBlockEntity box = VaultLootSupport.box(context, BOX);
    final ServerPlayerEntity opener = survivor(context).player();
    final ServerPlayerEntity inside = survivor(context).player();
    final ServerPlayerEntity outside =
        survivor(context).standingAt(context, VaultTestRig.OUTSIDE).player();
    CrewTestSupport.crewOf(opener, inside, outside);
    VaultLootSupport.use(context, opener, BOX);
    for (final ServerPlayerEntity member : List.of(opener, inside)) {
      VaultLootSupport.use(context, member, BOX);
      final List<ItemStack> shown = VaultLootSupport.shown(member);
      context.assertTrue(
          ItemStack.stacksEqual(
              shown,
              VaultLootRoll.roll(
                  context.getWorld(),
                  rig.site(),
                  context.getAbsolutePos(BOX),
                  DepositBoxKind.CREW,
                  member,
                  member.getUuid(),
                  CrewTake.FULL_PERCENT)),
          "Each member inside should get their own full roll");
      VaultLootSupport.takeEverything(member);
      member.closeHandledScreen();
      context.assertTrue(
          VaultLootSupport.carried(member) == VaultLootSupport.total(shown),
          "Everything shown should reach the player");
    }
    context.assertTrue(
        box.share(outside.getUuid()).isEmpty(), "A crewmate outside the ward gets no roll");
    VaultLootSupport.use(context, outside, BOX);
    context.assertFalse(
        VaultLootSupport.isViewing(outside), "Coming in after the opening pays nothing");
    CrewTestSupport.disband(context.getWorld().getServer(), opener, inside, outside);
    rig.finish(opener, inside, outside);
  }

  @GameTest(templateName = TEMPLATE, batchId = PICK_BATCH, tickLimit = LIMIT)
  public void onePlayerPicksTheTwinLockTwiceOver(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context).player();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));
    VaultLootSupport.use(context, player, LEFT);
    context.assertEquals(
        PickAttempts.shared().of(player.getUuid()).orElseThrow().totalTicks(),
        2 * LockTestSupport.FAST_PICKS.ticksFor(PickTier.DIAMOND),
        "the ticks one player needs for both keyholes");
    TestWaits.when(
        context,
        LIMIT / 2,
        () -> !isLocked(context),
        "A second pick in a row should open the box",
        () -> rig.finish(player));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void withLockpickingOffTheCrewBoxIsSimplyOpen(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context).player();
    LockTestSupport.withLockConfig(
        locks -> locks.withLockpickingEnabled(false),
        () -> {
          VaultLootSupport.use(context, player, BOX);
          context.assertTrue(
              VaultLootSupport.isViewing(player), "With lockpicking off the twin lock is ignored");
          player.closeHandledScreen();
        });
    rig.finish(player);
  }
}
