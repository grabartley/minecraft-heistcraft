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
    final TradedItem honest = new TradedItem(Items.EMERALD, 1);
    context.assertFalse(honest.matches(stolen(1)), "An honest trade should refuse it");
    context.assertTrue(honest.matches(new ItemStack(Items.EMERALD)), "Clean money still spends");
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
