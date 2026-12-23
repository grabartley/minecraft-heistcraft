package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.CrewShares;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.crew.CrewTestSupport;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.loot.BoxLock;
import com.grahambartley.heistcraft.vault.loot.CrewTake;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.GetawayLootRoll;
import com.grahambartley.heistcraft.vault.loot.RescueBoxes;
import com.grahambartley.heistcraft.vault.loot.VaultLootRoll;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.twin.TwinKeyholeBlock;
import com.grahambartley.heistcraft.vault.twin.TwinKeyholes;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class CrewShareGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-crew-share";
  private static final String REARM_BATCH = "vault-crew-share-rearm";
  private static final String LEFTOVERS_BATCH = "vault-crew-share-leftovers";
  private static final int LIMIT = 120;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);
  private static final BlockPos CREW_BOX = new BlockPos(3, 1, 7);
  private static final BlockPos KEYHOLE = new BlockPos(6, 2, 7);
  private static final BlockPos STAND = new BlockPos(5, 1, 7);
  private static final ChunkPos FIXED_SITE = new ChunkPos(4_100_000, 4_100_000);
  private static final UUID FIXED_PLAYER = new UUID(302L, 302L);
  private static final int BOXES = 400;
  private static final int HALF = 50;
  private static final int LEAST_FULL_GETAWAY = 8;
  private static final int MOST_TENTH_GETAWAY = 2;
  private static final double FAR_AWAY = 1_000.0;

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ConnectedTestPlayer survivor(final TestContext context) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, STAND);
  }

  private static void spendInside(
      final TestContext context,
      final VaultTestRig rig,
      final int seconds,
      final ServerPlayerEntity... players) {
    final List<UUID> ids = Stream.of(players).map(ServerPlayerEntity::getUuid).toList();
    for (int second = 0; second < seconds; second++) {
      VaultSites.of(context.getWorld()).updateRun(rig.site().key(), run -> run.withWardSecond(ids));
    }
  }

  private static List<ItemStack> expected(
      final TestContext context,
      final VaultTestRig rig,
      final ServerPlayerEntity player,
      final int percent) {
    return VaultLootRoll.roll(
        context.getWorld(),
        rig.site(),
        context.getAbsolutePos(BOX),
        DepositBoxKind.ORDINARY,
        player,
        player.getUuid(),
        percent);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrewOfTwoEachGetTheListedShare(final TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final ServerPlayerEntity leader = survivor(context).player();
    final ServerPlayerEntity member = survivor(context).player();
    CrewTestSupport.crewOf(leader, member);
    spendInside(context, rig, VaultRun.EARNING_SECONDS, leader, member);
    for (final ServerPlayerEntity player : List.of(leader, member)) {
      VaultLootSupport.use(context, player, BOX);
      context.assertTrue(
          ItemStack.stacksEqual(VaultLootSupport.shown(player), expected(context, rig, player, 75)),
          "Each of a crew of two should see a 75% share");
      player.closeHandledScreen();
    }
    CrewTestSupport.disband(context.getWorld().getServer(), leader, member);
    rig.finish(leader, member);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrewmateEarnsTheirShareByAMinuteInside(final TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final ServerPlayerEntity leader = survivor(context).player();
    final ConnectedTestPlayer late = survivor(context);
    CrewTestSupport.crewOf(leader, late.player());
    spendInside(context, rig, VaultRun.EARNING_SECONDS, leader);
    spendInside(context, rig, VaultRun.EARNING_SECONDS - 1, late.player());
    VaultLootSupport.use(context, late.player(), BOX);
    context.assertFalse(
        VaultLootSupport.isViewing(late.player()), "59 seconds inside is not enough");
    context.assertTrue(
        late.receivedMessageKeys().contains("heistcraft.deposit_box.not_earned"),
        "The player should be told why the box stays shut");
    VaultLootSupport.use(context, leader, BOX);
    context.assertTrue(
        ItemStack.stacksEqual(
            VaultLootSupport.shown(leader), expected(context, rig, leader, CrewTake.FULL_PERCENT)),
        "Only members with a minute inside make the crew bigger");
    leader.closeHandledScreen();
    spendInside(context, rig, 1, late.player());
    VaultLootSupport.use(context, late.player(), BOX);
    context.assertTrue(
        VaultLootSupport.isViewing(late.player()), "A full minute inside opens the box");
    late.player().closeHandledScreen();
    CrewTestSupport.disband(context.getWorld().getServer(), leader, late.player());
    rig.finish(leader, late.player());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void halfAShareRollsHalfTheItems(final TestContext context) {
    final BlockPos corner = context.getAbsolutePos(BlockPos.ORIGIN);
    final VaultSite site =
        VaultSite.fresh(
            FIXED_SITE,
            VaultTypes.WAYSTATION,
            new BlockBox(corner),
            List.of(new BlockBox(corner)),
            corner);
    final ServerPlayerEntity player = survivor(context).player();
    for (final double luck : List.of(0.0, 20.0)) {
      player.getAttributeInstance(EntityAttributes.GENERIC_LUCK).setBaseValue(luck);
      final int full = stacksOver(context, site, player, CrewTake.FULL_PERCENT);
      final int half = stacksOver(context, site, player, HALF);
      context.assertTrue(
          half * 2 > full * 0.9 && half * 2 < full * 1.1,
          "With luck " + luck + " half a share rolled " + half + " stacks against " + full);
    }
    ConnectedTestPlayer.finish(context, player);
  }

  private static int stacksOver(
      final TestContext context,
      final VaultSite site,
      final ServerPlayerEntity player,
      final int percent) {
    int stacks = 0;
    for (int box = 0; box < BOXES; box++) {
      stacks +=
          VaultLootRoll.roll(
                  context.getWorld(),
                  site,
                  new BlockPos(box, 0, 0),
                  DepositBoxKind.ORDINARY,
                  player,
                  FIXED_PLAYER,
                  percent)
              .size();
    }
    return stacks;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theGetawayEmeraldsFollowTheShare(final TestContext context) {
    final ServerPlayerEntity player = survivor(context).player();
    final int full =
        GetawayLootRoll.roll(context.getWorld(), player, false, CrewTake.FULL_PERCENT)
            .getFirst()
            .getCount();
    final int least =
        GetawayLootRoll.roll(context.getWorld(), player, false, CrewShares.LOWEST)
            .getFirst()
            .getCount();
    context.assertTrue(full >= LEAST_FULL_GETAWAY, "A full getaway paid " + full);
    context.assertTrue(
        least >= 1 && least <= MOST_TENTH_GETAWAY, "A tenth of a getaway paid " + least);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = LEFTOVERS_BATCH, tickLimit = LIMIT)
  public void whatARobberLeftBehindWaitsInTheirRescueBox(final TestContext context) {
    final VaultTestRig rig =
        rig(context).with(VaultFixture.DEPOSIT_BOX, BOX).with(VaultFixture.RESCUE_BOX, CREW_BOX);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final DepositBoxBlockEntity rescue =
        VaultLootSupport.place(context, CREW_BOX, DepositBoxKind.RESCUE);
    final ServerPlayerEntity player = survivor(context).player();
    box.hold(
        player.getUuid(), List.of(new ItemStack(Items.BREAD, 5), new ItemStack(Items.EMERALD, 9)));
    box.hold(FIXED_PLAYER, List.of(new ItemStack(Items.BREAD, 7)));
    VaultLootSupport.use(context, player, BOX);
    VaultLootSupport.click(player, 0);
    player.closeHandledScreen();
    player.refreshPositionAndAngles(
        player.getX() + FAR_AWAY, player.getY(), player.getZ(), 0.0f, 0.0f);
    VaultRestoration.rearm(context.getWorld(), rig.site());
    TestWaits.when(
        context,
        LIMIT - 20,
        () -> box.share(player.getUuid()).isEmpty(),
        "The re-arm should empty the box",
        () -> {
          final List<ItemStack> waiting = rescue.share(player.getUuid()).orElseThrow().stacks();
          context.assertTrue(
              waiting.size() == 1
                  && waiting.getFirst().isOf(Items.EMERALD)
                  && waiting.getFirst().getCount() == 9,
              "The emeralds left behind should wait in the rescue box, not " + waiting);
          context.assertTrue(
              player.getInventory().count(Items.BREAD) == 5, "What was taken stays taken");
          context.assertTrue(
              rescue.share(FIXED_PLAYER).isEmpty(), "A share nobody started is not owed");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = LEFTOVERS_BATCH, tickLimit = LIMIT)
  public void sharedLootLeftBehindGoesToWhoeverTookLast(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    final DepositBoxBlockEntity rescue =
        VaultLootSupport.place(context, CREW_BOX, DepositBoxKind.RESCUE);
    rig.with(VaultFixture.DEPOSIT_BOX, BOX).with(VaultFixture.RESCUE_BOX, CREW_BOX);
    final ServerPlayerEntity first = survivor(context).player();
    final ServerPlayerEntity last = survivor(context).player();
    box.hold(
        DepositBoxBlockEntity.SHARED_SHARE,
        List.of(
            new ItemStack(Items.BREAD),
            new ItemStack(Items.APPLE),
            new ItemStack(Items.CARROT),
            new ItemStack(Items.EMERALD, 9)));
    VaultLootSupport.withVaults(
        vaults -> vaults.withPerPlayerLoot(false),
        () -> {
          int slot = 0;
          for (final ServerPlayerEntity taker : List.of(last, first, last)) {
            VaultLootSupport.use(context, taker, BOX);
            VaultLootSupport.click(taker, slot++);
            taker.closeHandledScreen();
          }
        });
    RescueBoxes.depositLeftovers(context.getWorld(), rig.site(), box);
    context.assertTrue(
        rescue.share(first.getUuid()).isEmpty(), "Shared loot should wait for one player only");
    context.assertTrue(
        rescue.share(last.getUuid()).orElseThrow().stacks().getFirst().getCount() == 9,
        "The emeralds left should wait for whoever took last");
    rig.finish(first, last);
  }

  @GameTest(templateName = TEMPLATE, batchId = REARM_BATCH, tickLimit = LIMIT)
  public void aReArmedVaultPaysTheSamePlayerAgain(final TestContext context) {
    final VaultTestRig rig =
        rig(context)
            .with(VaultFixture.DEPOSIT_BOX, BOX)
            .with(VaultFixture.CREW_BOX, CREW_BOX)
            .with(VaultFixture.TWIN_KEYHOLE, KEYHOLE);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    VaultLootSupport.place(context, CREW_BOX, DepositBoxKind.CREW);
    context.setBlockState(
        KEYHOLE, TwinKeyholes.block().getDefaultState().with(TwinKeyholeBlock.TURNED, true));
    final ConnectedTestPlayer robber = survivor(context);
    final ServerPlayerEntity player = robber.player();
    for (final BlockPos taken : List.of(BOX, CREW_BOX)) {
      VaultLootSupport.use(context, player, taken);
      VaultLootSupport.takeEverything(player);
      player.closeHandledScreen();
    }
    player.refreshPositionAndAngles(
        player.getX() + FAR_AWAY, player.getY(), player.getZ(), 0.0f, 0.0f);
    VaultRestoration.rearm(context.getWorld(), rig.site());
    TestWaits.when(
        context,
        LIMIT - 20,
        () -> box.share(player.getUuid()).isEmpty(),
        "The re-arm should empty the boxes for a new run",
        () -> {
          context.assertTrue(
              context.getBlockState(CREW_BOX).get(DepositBoxBlock.LOCK) == BoxLock.TWIN,
              "The crew box should be locked again");
          context.assertFalse(
              context.getBlockState(KEYHOLE).get(TwinKeyholeBlock.TURNED),
              "The keyhole should be turned back");
          context.setBlockState(
              BOX, context.getBlockState(BOX).with(DepositBoxBlock.LOCK, BoxLock.NONE));
          robber.standingAt(context, STAND);
          VaultLootSupport.use(context, player, BOX);
          context.assertFalse(
              VaultLootSupport.shown(player).isEmpty(), "A new run pays the same player again");
          player.closeHandledScreen();
          rig.finish(player);
        });
  }
}
