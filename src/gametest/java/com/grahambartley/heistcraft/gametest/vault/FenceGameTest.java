package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.fence.FenceOffers;
import com.grahambartley.heistcraft.fence.FenceSoftFooting;
import com.grahambartley.heistcraft.fence.Fences;
import com.grahambartley.heistcraft.fence.LockOil;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.pick.PickCondition;
import com.grahambartley.heistcraft.lock.pick.PickControl;
import com.grahambartley.heistcraft.lock.pick.PickPause;
import com.grahambartley.heistcraft.lock.pick.PickPuzzle;
import com.grahambartley.heistcraft.lock.pick.PuzzleAttempt;
import com.grahambartley.heistcraft.lock.pick.PuzzleDifficulty;
import com.grahambartley.heistcraft.vault.enemy.BellringerEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import com.grahambartley.heistcraft.vault.loot.StolenStamp;
import com.grahambartley.shared.guns.api.GunItem;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradedItem;
import net.minecraft.village.VillagerData;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public final class FenceGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final String BATCH = "fence";
  private static final BlockPos WHERE = new BlockPos(1, 1, 1);
  private static final int SLIP_TICKS = 20;
  private static final int HELD_FAST = 5;

  private static ItemStack stolen(final int count) {
    final ItemStack stack = new ItemStack(Items.EMERALD, count);
    StolenStamp.stamp(stack);
    return stack;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void anHonestTradeRefusesAStolenStack(final TestContext context) {
    final TradedItem honest = new TradedItem(Items.EMERALD, 1);
    final boolean refused = !honest.matches(stolen(1));
    final boolean cleanSpends = honest.matches(new ItemStack(Items.EMERALD));
    context.assertTrue(refused, "An honest trade should refuse it");
    context.assertTrue(cleanSpends, "Clean money still spends");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aFenceTakesStolenEmeraldsAndNothingElse(final TestContext context) {
    final VillagerEntity fence = Fences.spawnAt(context.getWorld(), context.getAbsolutePos(WHERE));
    FenceOffers.settle(fence, 0);
    final TradeOffer laundering = fence.getOffers().get(0);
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
    TestSettings.of(VaultConfig.VAULTS_ENABLED, false)
        .during(
            context,
            () -> {
              final VillagerEntity fence =
                  Fences.spawnAt(context.getWorld(), context.getAbsolutePos(WHERE));
              FenceOffers.settle(fence, 0);
              context.assertFalse(
                  fence.getOffers().isEmpty(), "A standing Fence should keep trading");
              final TradedItem price = fence.getOffers().get(0).getFirstBuyItem();
              final int count = price.count();
              context.assertTrue(price.matches(stolen(count)), "Stolen money should spend here");
              context.assertTrue(
                  price.matches(new ItemStack(Items.EMERALD, count)), "So should clean money");
              context.assertTrue(
                  new TradedItem(Items.EMERALD, 1).matches(stolen(1)),
                  "With vaults off nobody is stuck with stolen money");
              fence.discard();
            });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = "fence-guns-off", tickLimit = 20)
  public void withGunsOffAMasterFenceSellsNoGuns(final TestContext context) {
    context.assertTrue(sellsGuns(context), "A master Fence should sell guns");
    TestSettings.of(GunConfig.GUNS_ENABLED, false)
        .during(
            context,
            () -> context.assertFalse(sellsGuns(context), "With guns off he should sell none"));
    context.complete();
  }

  private static boolean sellsGuns(final TestContext context) {
    final VillagerEntity fence = Fences.spawnAt(context.getWorld(), context.getAbsolutePos(WHERE));
    fence.setAiDisabled(true);
    fence.setVillagerData(fence.getVillagerData().withLevel(VillagerData.MAX_LEVEL));
    FenceOffers.settle(fence, 0);
    final boolean guns =
        fence.getOffers().stream()
            .anyMatch(offer -> offer.getSellItem().getItem() instanceof GunItem);
    fence.discard();
    return guns;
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

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aFenceIsCalledAFence(final TestContext context) {
    final VillagerEntity fence = Fences.spawnAt(context.getWorld(), context.getAbsolutePos(WHERE));
    final String name = fence.getName().getString();
    fence.discard();
    context.assertTrue("Fence".equals(name), "Shown as " + name);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aFenceLeavesHisOffersAloneWhileTrading(final TestContext context) {
    final VillagerEntity fence = Fences.spawnAt(context.getWorld(), context.getAbsolutePos(WHERE));
    fence.setAiDisabled(true);
    fence.getOffers().clear();
    fence.setCustomer(context.createMockPlayer(GameMode.SURVIVAL));
    FenceOffers.settle(fence, 0);
    final boolean untouched = fence.getOffers().isEmpty();
    fence.setCustomer(null);
    FenceOffers.settle(fence, 0);
    final boolean filled = !fence.getOffers().isEmpty();
    fence.discard();
    context.assertTrue(untouched, "An open trade screen should keep its offers");
    context.assertTrue(filled, "With nobody trading the offers should settle");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aTradeAskingForAnotherComponentStillRefusesStolenMoney(final TestContext context) {
    final TradedItem named =
        new TradedItem(Items.EMERALD, 1)
            .withComponents(
                wanted -> wanted.add(DataComponentTypes.CUSTOM_NAME, Text.literal("Named")));
    final ItemStack stolen = stolen(1);
    stolen.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Named"));
    final boolean refused = !named.matches(stolen);
    context.assertTrue(refused, "Only the stolen component should let stolen money through");
    context.complete();
  }

  private static PuzzleAttempt strained(final int strain) {
    return new PuzzleAttempt(
        UUID.randomUUID(),
        World.OVERWORLD,
        BlockPos.ORIGIN,
        Vec3d.ZERO,
        new PickPuzzle(0, new PuzzleDifficulty(1, 1, SLIP_TICKS)),
        PickTier.IRON,
        new PickCondition(LockItems.lockpick().durability(), LockItems.lockpick().durability()),
        PickControl.RESTING,
        0,
        0,
        strain,
        1,
        PickPause.NONE);
  }

  private static ServerPlayerEntity survivor(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.getAbilities().creativeMode = false;
    return player;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void lockOilWaitsForThreeQuartersOfTheStrain(final TestContext context) {
    final ServerPlayerEntity player = survivor(context);
    final ItemStack oil = new ItemStack(Fences.lockOil(), 2);
    player.getInventory().setStack(3, oil);
    context.assertEquals(0, LockOil.easing(player, strained(14)), "Below 75% nothing eases");
    context.assertEquals(2, oil.getCount(), "Below 75% no oil is used");
    context.assertEquals(15, LockOil.easing(player, strained(15)), "At 75% all strain eases");
    context.assertEquals(1, oil.getCount(), "Easing uses one oil");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void noLockOilEasesNothing(final TestContext context) {
    context.assertEquals(
        0, LockOil.easing(survivor(context), strained(SLIP_TICKS)), "No oil, no easing");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aFenceWithOldLessonsLearnsTheNewOnes(final TestContext context) {
    final VillagerEntity fence = Fences.spawnAt(context.getWorld(), context.getAbsolutePos(WHERE));
    fence.setAiDisabled(true);
    FenceOffers.settle(fence, 0);
    final TradeOfferList offers = fence.getOffers();
    final int count = offers.size();
    final TradeOffer cutters =
        offers.stream()
            .filter(offer -> offer.getSellItem().isOf(VaultKit.ropeCutters()))
            .findFirst()
            .orElseThrow();
    context.assertTrue(cutters.getMerchantExperience() == 3, "Rope cutters teach three");
    context.assertTrue(
        offers.stream()
            .filter(offer -> offer.getSellItem().isOf(Items.EMERALD))
            .allMatch(offer -> offer.getMerchantExperience() == 0),
        "Laundering teaches nothing");
    offers.remove(cutters);
    offers.add(
        new TradeOffer(
            cutters.getFirstBuyItem(),
            cutters.getSellItem(),
            cutters.getMaxUses(),
            8,
            cutters.getPriceMultiplier()));
    FenceOffers.settle(fence, 0);
    context.assertTrue(offers.size() == count, "The old offer is swapped, not kept beside the new");
    context.assertTrue(
        offers.stream()
            .filter(offer -> offer.getSellItem().isOf(VaultKit.ropeCutters()))
            .allMatch(offer -> offer.getMerchantExperience() == 3),
        "The old lesson is gone");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void softBootsWalkSoftly(final TestContext context) {
    final PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
    context.assertFalse(FenceSoftFooting.walksSoftly(player), "Bare feet are not soft");
    player.equipStack(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
    context.assertFalse(FenceSoftFooting.walksSoftly(player), "Leather boots are not soft");
    player.equipStack(EquipmentSlot.FEET, new ItemStack(Fences.softBoots()));
    context.assertTrue(FenceSoftFooting.walksSoftly(player), "Soft boots are");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void softBootsWearOutLikeLeatherBoots(final TestContext context) {
    final ItemStack soft = new ItemStack(Fences.softBoots());
    context.assertTrue(soft.isDamageable(), "Soft boots wear out");
    context.assertTrue(
        soft.getMaxDamage() == new ItemStack(Items.LEATHER_BOOTS).getMaxDamage(),
        "They last as long as leather boots");
    context.assertTrue(soft.getMaxCount() == 1, "They do not stack");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void manaclesHoldABellringerAndAreUsedUp(final TestContext context) {
    final BellringerEntity ringer = context.spawnEntity(VaultEnemies.BELLRINGER, WHERE);
    ringer.setAiDisabled(true);
    final PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
    final ItemStack manacles = new ItemStack(Fences.manacles());
    final ActionResult result =
        manacles.getItem().useOnEntity(manacles, player, ringer, Hand.MAIN_HAND);
    context.assertTrue(result == ActionResult.SUCCESS, "A bellringer can be manacled");
    context.expectEntityHasEffect(ringer, StatusEffects.SLOWNESS, HELD_FAST);
    context.assertTrue(manacles.isEmpty(), "Manacles are used up");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void manaclesPassOverEveryoneElse(final TestContext context) {
    final VillagerEntity villager = context.spawnEntity(EntityType.VILLAGER, WHERE);
    villager.setAiDisabled(true);
    final PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
    final ItemStack manacles = new ItemStack(Fences.manacles());
    final ActionResult result =
        manacles.getItem().useOnEntity(manacles, player, villager, Hand.MAIN_HAND);
    context.assertTrue(result == ActionResult.PASS, "Only a bellringer can be manacled");
    context.assertFalse(manacles.isEmpty(), "Nothing was used");
    context.complete();
  }
}
