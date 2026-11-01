package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.fence.FenceOffers;
import com.grahambartley.moredoors.fence.Fences;
import com.grahambartley.moredoors.vault.loot.StolenStamp;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;

public final class FenceGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final String BATCH = "fence";
  private static final BlockPos WHERE = new BlockPos(1, 1, 1);

  private static ItemStack stolen(final int count) {
    final ItemStack stack = new ItemStack(Items.EMERALD, count);
    StolenStamp.stamp(stack);
    return stack;
  }

  private static void vaultsOn(final TestContext context, final boolean on) {
    final MoreDoorsConfig config = ServerConfigHolder.current();
    ServerConfigHolder.service()
        .orElseThrow()
        .update(config.withVaults(config.vaults().withVaultsEnabled(on)));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void anHonestTradeRefusesAStolenStack(final TestContext context) {
    vaultsOn(context, true);
    final TradedItem honest = new TradedItem(Items.EMERALD, 1);
    final boolean refused = !honest.matches(stolen(1));
    final boolean cleanSpends = honest.matches(new ItemStack(Items.EMERALD));
    vaultsOn(context, false);
    context.assertTrue(refused, "An honest trade should refuse it");
    context.assertTrue(cleanSpends, "Clean money still spends");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aFenceTakesStolenEmeraldsAndNothingElse(final TestContext context) {
    vaultsOn(context, true);
    final VillagerEntity fence = Fences.spawnAt(context.getWorld(), context.getAbsolutePos(WHERE));
    FenceOffers.settle(fence);
    final TradeOffer laundering = fence.getOffers().get(0);
    vaultsOn(context, false);
    context.assertTrue(
        laundering.getFirstBuyItem().matches(stolen(3)), "Stolen money should spend here");
    context.assertFalse(
        laundering.getFirstBuyItem().matches(new ItemStack(Items.EMERALD, 3)),
        "A Fence takes no clean money");
    context.assertFalse(
        StolenStamp.isStolen(laundering.getSellItem()), "What he sells is never stamped");
    fence.discard();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void withVaultsOffAFenceKeepsTradingAndTakesBothKinds(final TestContext context) {
    vaultsOn(context, false);
    final VillagerEntity fence = Fences.spawnAt(context.getWorld(), context.getAbsolutePos(WHERE));
    FenceOffers.settle(fence);
    context.assertFalse(fence.getOffers().isEmpty(), "A standing Fence should keep trading");
    final TradedItem price = fence.getOffers().get(0).getFirstBuyItem();
    final int count = price.count();
    context.assertTrue(price.matches(stolen(count)), "Stolen money should spend here");
    context.assertTrue(price.matches(new ItemStack(Items.EMERALD, count)), "So should clean money");
    context.assertTrue(
        new TradedItem(Items.EMERALD, 1).matches(stolen(1)),
        "With vaults off nobody is stuck with stolen money");
    fence.discard();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aFenceKeepsHisJobAndNeverDespawns(final TestContext context) {
    final VillagerEntity fence = Fences.spawnAt(context.getWorld(), context.getAbsolutePos(WHERE));
    context.waitAndRun(
        40,
        () -> {
          context.assertTrue(Fences.isFence(fence), "He should keep his job with no job site");
          context.assertTrue(fence.isPersistent(), "He should stay");
          fence.discard();
          context.complete();
        });
  }
}
