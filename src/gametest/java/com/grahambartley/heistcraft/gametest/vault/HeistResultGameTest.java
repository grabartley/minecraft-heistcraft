package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.crew.CrewTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.network.HeistResultPayload;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultOccupants;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.clock.HeistClocks;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.result.HeistOutcome;
import com.grahambartley.heistcraft.vault.result.HeistResult;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.shared.guns.api.GunEvents;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class HeistResultGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "heist-result";
  private static final int LIMIT = 160;
  private static final int WAIT_TICKS = 60;
  private static final int RINGING = 80;
  private static final double HEARD_AT = 16.0;
  private static final BlockPos ORDINARY = new BlockPos(6, 1, 7);
  private static final BlockPos PRIZE = new BlockPos(6, 2, 7);
  private static final BlockPos BONUS = new BlockPos(6, 3, 7);
  private static final BlockPos ABOVE_THE_SITE = new BlockPos(4, 8, 1);
  private static final BlockPos BY_THE_BOXES = new BlockPos(5, 1, 7);

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ConnectedTestPlayer robber(final TestContext context, final String name) {
    return ConnectedTestPlayer.join(context, name)
        .inSurvival()
        .standingAt(context, BY_THE_BOXES)
        .listeningTo(HeistResultPayload.ID);
  }

  private static void loot(
      final TestContext context, final ServerPlayerEntity player, final BlockPos box) {
    VaultLootSupport.use(context, player, box);
    VaultLootSupport.takeEverything(player);
    player.closeHandledScreen();
  }

  private static void leave(final VaultTestRig rig, final ServerPlayerEntity player) {
    VaultEvents.LEFT.invoker().onPlayerAtSite(player.getServerWorld(), rig.site(), player);
  }

  private static HeistDeeds deeds(final VaultTestRig rig, final ServerPlayerEntity player) {
    return rig.site().run().deedsOf(player.getUuid());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void lootFromTwoVisitsMakesAPerfectJobAndEachMemberGetsTheirOwn(
      final TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultLootSupport.place(context, ORDINARY, DepositBoxKind.ORDINARY);
    VaultLootSupport.place(context, PRIZE, DepositBoxKind.TOP);
    VaultLootSupport.place(context, BONUS, DepositBoxKind.BONUS);
    for (final BlockPos box : List.of(ORDINARY, PRIZE, BONUS)) {
      rig.with(VaultFixture.DEPOSIT_BOX, box);
    }
    final ConnectedTestPlayer first = robber(context, "result-first");
    final ConnectedTestPlayer second = robber(context, "result-second");
    CrewTestSupport.crewOf(first.player(), second.player());
    rig.spendInside(60, first.player(), second.player());

    loot(context, first.player(), ORDINARY);
    leave(rig, first.player());
    context.assertTrue(first.receivedHeistResults().isEmpty(), "Leaving early is no getaway");
    loot(context, first.player(), PRIZE);
    leave(rig, first.player());

    final HeistResult perfect = first.receivedHeistResults().getFirst();
    context.assertEquals(perfect.outcome(), HeistOutcome.PERFECT_JOB, "the first result");
    context.assertEquals(perfect.approach(), Approach.GHOST, "the first approach");
    context.assertTrue(second.receivedHeistResults().isEmpty(), "A result is its player's alone");

    loot(context, second.player(), PRIZE);
    leave(rig, second.player());
    context.assertEquals(
        second.receivedHeistResults().getFirst().outcome(),
        HeistOutcome.NOT_A_SCRATCH,
        "the second result");
    context.assertEquals(first.receivedHeistResults().size(), 1, "results the first was sent");
    CrewTestSupport.disband(context.getWorld().getServer(), first.player(), second.player());
    rig.finish(first.player(), second.player());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aUniqueTakenFromABoxIsInTheResult(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ConnectedTestPlayer joined = robber(context, "result-unique");
    final ServerPlayerEntity player = joined.player();
    final ItemStack unique =
        new ItemStack(
            context
                .getWorld()
                .getRegistryManager()
                .get(Registries.ITEM.getKey())
                .getEntryList(VaultItems.UNIQUES)
                .orElseThrow()
                .get(0));
    VaultLootSupport.place(context, PRIZE, DepositBoxKind.TOP)
        .hold(player.getUuid(), List.of(unique.copy()));

    loot(context, player, PRIZE);
    leave(rig, player);

    context.assertEquals(
        joined.receivedHeistResults().getFirst().uniques(),
        List.of(Registries.ITEM.getId(unique.getItem())),
        "uniques in the result");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void anAlarmIsLoudOnlyForThoseWhoWereInside(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity inside = robber(context, "result-inside").player();
    final ConnectedTestPlayer away =
        robber(context, "result-away").standingAt(context, ABOVE_THE_SITE);
    away.player().setNoGravity(true);
    CrewTestSupport.crewOf(inside, away.player());
    HeistClocks.start(context.getWorld(), rig.site().entrance(), inside);
    TestWaits.when(
        context,
        WAIT_TICKS,
        () -> VaultOccupants.siteOf(inside).isPresent(),
        "The robber should be seen inside",
        () -> {
          rig.heatTo(100);
          rig.heatTo(0);
          context.assertTrue(deeds(rig, inside).loud(), "A short alarm counts for who was there");
          context.assertTrue(
              rig.site().run().clockOf(away.player().getUuid()).orElseThrow().alarmed(),
              "The clock at home should have seen the alarm");
          context.assertFalse(deeds(rig, away.player()).loud(), "Nobody at home was loud");
          CrewTestSupport.disband(context.getWorld().getServer(), inside, away.player());
          rig.finish(inside, away.player());
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void walkingInOnARingingAlarmIsLoud(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ConnectedTestPlayer late =
        robber(context, "result-late").standingAt(context, ABOVE_THE_SITE);
    final ServerPlayerEntity player = late.player();
    rig.heatTo(RINGING);
    context.assertFalse(deeds(rig, player).loud(), "Nobody outside was loud");
    late.standingAt(context, BY_THE_BOXES);
    TestWaits.when(
        context,
        WAIT_TICKS,
        () -> deeds(rig, player).loud(),
        "Robbing a vault with its alarm ringing should be loud",
        () -> rig.finish(player));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aUniformAndALoudShotAreRememberedAfterAVisitEnds(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = robber(context, "result-uniform").player();
    player.equipStack(EquipmentSlot.CHEST, new ItemStack(HeistGear.uniform()));
    HeistClocks.start(context.getWorld(), rig.site().entrance(), player);
    TestWaits.when(
        context,
        WAIT_TICKS,
        () -> deeds(rig, player).disguised(),
        "A uniform worn inside should be recorded",
        () -> {
          context.assertFalse(deeds(rig, player).loud(), "Nothing loud has happened yet");
          GunEvents.FIRED
              .invoker()
              .fired(
                  new GunEvents.Shot(
                      player,
                      Hand.MAIN_HAND,
                      new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL)),
                      ItemStack.EMPTY,
                      null,
                      HEARD_AT));
          leave(rig, player);
          context.assertTrue(deeds(rig, player).disguised(), "The uniform should be remembered");
          context.assertTrue(deeds(rig, player).loud(), "The shot should be remembered");
          rig.finish(player);
        });
  }
}
