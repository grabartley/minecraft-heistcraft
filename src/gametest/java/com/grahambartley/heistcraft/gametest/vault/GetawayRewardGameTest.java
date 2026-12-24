package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.loot.CrewTake;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.GetawayLootRoll;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class GetawayRewardGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-getaway";
  private static final int LIMIT = 120;
  private static final int EMERALD_STACKS = 1;
  private static final int RESERVE_EXTRA_ROLLS = 2;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);
  private static final BlockPos ORDINARY = new BlockPos(6, 2, 7);

  private static ServerPlayerEntity survivor(final TestContext context) {
    return ConnectedTestPlayer.join(context)
        .inSurvival()
        .standingAt(context, new BlockPos(5, 1, 7))
        .player();
  }

  private static ServerPlayerEntity looting(
      final TestContext context, final VaultTestRig rig, final DepositBoxKind kind) {
    VaultLootSupport.place(context, BOX, kind);
    final ServerPlayerEntity player = survivor(context);
    empty(context, player, BOX);
    return player;
  }

  private static void leave(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity player) {
    VaultEvents.LEFT.invoker().onPlayerAtSite(context.getWorld(), rig.site(), player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void gettingAwayWithTheTopPrizePaysOnce(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = looting(context, rig, DepositBoxKind.TOP);
    context.assertTrue(
        rig.site().run().owesGetaway(player.getUuid()), "The top prize owes a getaway");

    leave(context, rig, player);
    final int paid = VaultLootSupport.carried(player);
    context.assertTrue(paid > 0, "Getting away should put a prize in the inventory");
    context.assertTrue(
        VaultItems.stolenCount(player) > 0, "The getaway always pays some stolen emeralds");
    context.assertFalse(
        rig.site().run().owesGetaway(player.getUuid()), "A getaway is paid only once");

    leave(context, rig, player);
    context.assertTrue(
        VaultLootSupport.carried(player) == paid, "Leaving again should pay nothing more");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void dyingWithThePrizeStillPaysOnceOnTheNextWayOut(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = looting(context, rig, DepositBoxKind.TOP);

    player.kill();
    leave(context, rig, player);
    context.assertTrue(
        rig.site().run().owesGetaway(player.getUuid()), "Dying inside should keep it owed");

    final ServerPlayerEntity back =
        context
            .getWorld()
            .getServer()
            .getPlayerManager()
            .respawnPlayer(player, false, Entity.RemovalReason.KILLED);
    back.changeGameMode(GameMode.SURVIVAL);
    back.getInventory().clear();
    leave(context, rig, back);
    final int paid = VaultLootSupport.carried(back);
    context.assertTrue(paid > 0, "The next visit they leave alive should pay");
    leave(context, rig, back);
    context.assertTrue(VaultLootSupport.carried(back) == paid, "It should pay only once");
    rig.finish(back);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aReArmEndsTheChanceOfALaterGetaway(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = looting(context, rig, DepositBoxKind.TOP);
    VaultSites.of(context.getWorld()).updateRun(rig.site().key(), VaultRun::rearmed);

    leave(context, rig, player);
    context.assertTrue(
        VaultLootSupport.carried(player) == 0, "A prize from the run before pays nothing");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void anExtraRollAddsOneMoreStack(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.DEEP_RESERVE, LockMetal.IRON);
    final ServerPlayerEntity player = survivor(context);
    for (final int extra : new int[] {0, 1}) {
      final int stacks =
          GetawayLootRoll.roll(context.getWorld(), rig.site(), player, CrewTake.FULL_PERCENT, extra)
              .size();
      context.assertTrue(
          stacks == EMERALD_STACKS + RESERVE_EXTRA_ROLLS + extra,
          extra + " extra rolls paid " + stacks + " stacks");
    }
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPerfectJobIsPaidOneMoreRoll(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.DEEP_RESERVE, LockMetal.IRON)
            .with(VaultFixture.DEPOSIT_BOX, BOX)
            .with(VaultFixture.DEPOSIT_BOX, ORDINARY);
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    VaultLootSupport.place(context, ORDINARY, DepositBoxKind.ORDINARY);
    final ServerPlayerEntity perfect = survivor(context);
    final ServerPlayerEntity partial = survivor(context);
    empty(context, perfect, ORDINARY);
    empty(context, perfect, BOX);
    empty(context, partial, BOX);

    for (final ServerPlayerEntity player : List.of(perfect, partial)) {
      final List<ItemStack> expected =
          GetawayLootRoll.roll(
              context.getWorld(),
              rig.site(),
              player,
              CrewTake.of(rig.site().run(), player).percent(),
              player == perfect ? 1 : 0);
      leave(context, rig, player);
      context.assertEquals(counts(player.getInventory().main), counts(expected), "getaway payout");
    }
    rig.finish(perfect, partial);
  }

  private static void empty(
      final TestContext context, final ServerPlayerEntity player, final BlockPos box) {
    VaultLootSupport.use(context, player, box);
    VaultLootSupport.takeEverything(player);
    player.closeHandledScreen();
    player.getInventory().clear();
  }

  private static Map<Item, Integer> counts(final List<ItemStack> stacks) {
    return stacks.stream()
        .filter(stack -> !stack.isEmpty())
        .collect(Collectors.toMap(ItemStack::getItem, ItemStack::getCount, Integer::sum));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void leavingWithoutTheTopPrizePaysNothing(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = looting(context, rig, DepositBoxKind.ORDINARY);

    leave(context, rig, player);
    context.assertTrue(
        VaultLootSupport.carried(player) == 0, "Only the top prize earns a getaway reward");
    rig.finish(player);
  }
}
