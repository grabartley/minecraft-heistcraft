package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.config.LocksmithConfig;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.knock.Doorbells;
import com.grahambartley.heistcraft.lock.KeyAccess;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockItem;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.locksmith.KeyCutting;
import com.grahambartley.heistcraft.locksmith.LocksmithTrades;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.MerchantScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.TradeOffer;

public final class LocksmithTradeGameTest implements FabricGameTest {

  private static final String BATCH = "locksmith-trades";
  private static final String TEMPLATE = LockTestSupport.DOOR_TEMPLATE;
  private static final BlockPos STALL = new BlockPos(2, 1, 2);
  private static final BlockPos OTHER_STALL = new BlockPos(0, 1, 0);
  private static final BlockPos BUYER = new BlockPos(1, 1, 2);
  private static final BlockPos OTHER_BUYER = new BlockPos(3, 1, 2);
  private static final int PLENTY = 64;
  private static final int GOLD_LOCK_PRICE = 4;
  private static final int COPY_PRICE = 1;

  private static boolean isGoldLock(final ItemStack sold) {
    return sold.isOf(LockItems.lock(LockMetal.GOLD));
  }

  private static UUID idOfTheLock(final ServerPlayerEntity player, final LockMetal metal) {
    for (int slot = 0; slot < player.getInventory().size(); slot++) {
      final ItemStack stack = player.getInventory().getStack(slot);
      if (stack.isOf(LockItems.lock(metal))) {
        return LockIdentity.of(stack)
            .orElseThrow(() -> new IllegalStateException("A bought lock should have an id"));
      }
    }
    throw new IllegalStateException("No lock was bought");
  }

  private static Set<Item> soldAt(final TestContext context, final int level) {
    final VillagerEntity villager = LocksmithTestSupport.locksmith(context, STALL, level);
    return villager.getOffers().stream()
        .map(offer -> offer.getSellItem().getItem())
        .collect(Collectors.toSet());
  }

  private static Set<Item> boughtAt(final TestContext context, final int level) {
    final VillagerEntity villager = LocksmithTestSupport.locksmith(context, STALL, level);
    return villager.getOffers().stream()
        .filter(offer -> offer.getSellItem().isOf(Items.EMERALD))
        .map(offer -> offer.getOriginalFirstBuyItem().getItem())
        .collect(Collectors.toSet());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void everyLevelOffersItsWholeRowOfTheTable(TestContext context) {
    context.assertTrue(
        soldAt(context, LocksmithTrades.NOVICE)
            .containsAll(List.of(LockItems.lockpick(), LockItems.keyring(), Items.EMERALD)),
        "A novice sells picks and keyrings, and buys");
    context.assertTrue(
        soldAt(context, LocksmithTrades.APPRENTICE)
            .containsAll(List.of(LockItems.lock(LockMetal.GOLD), LockItems.lock(LockMetal.COPPER))),
        "An apprentice sells gold and copper locks");
    context.assertTrue(
        soldAt(context, LocksmithTrades.JOURNEYMAN).contains(LockItems.lock(LockMetal.IRON)),
        "A journeyman sells iron locks");
    context.assertTrue(
        soldAt(context, LocksmithTrades.EXPERT)
            .containsAll(List.of(LockItems.lock(LockMetal.DIAMOND), Doorbells.item())),
        "An expert sells diamond locks and doorbells");
    context.assertTrue(
        boughtAt(context, LocksmithTrades.NOVICE).equals(Set.of(Items.IRON_NUGGET)),
        "A novice buys iron nuggets");
    context.assertTrue(
        boughtAt(context, LocksmithTrades.APPRENTICE).equals(Set.of(Items.COPPER_INGOT)),
        "An apprentice buys copper ingots");
    context.assertTrue(
        boughtAt(context, LocksmithTrades.JOURNEYMAN).equals(Set.of(Items.GOLD_INGOT)),
        "A journeyman buys gold ingots");
    context.assertTrue(
        boughtAt(context, LocksmithTrades.EXPERT).equals(Set.of(Items.TRIPWIRE_HOOK)),
        "An expert buys tripwire hooks");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void masterKeepsItsSellingSlotEmptyAndBuysDiamonds(TestContext context) {
    context.assertTrue(
        soldAt(context, LocksmithTrades.MASTER).equals(Set.of(Items.EMERALD)),
        "With vaults off a master sells nothing");
    context.assertTrue(
        boughtAt(context, LocksmithTrades.MASTER).equals(Set.of(Items.DIAMOND)),
        "A master buys diamonds");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void noLevelSellsANetheriteLock(TestContext context) {
    for (int level = LocksmithTrades.NOVICE; level <= LocksmithTrades.MASTER; level++) {
      context.assertFalse(
          soldAt(context, level).contains(LockItems.lock(LockMetal.NETHERITE)),
          "Level " + level + " sold a netherite lock");
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void shiftClickBuysOneLockWithOneMatchingKey(TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BUYER);
    final VillagerEntity villager =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.APPRENTICE);
    LocksmithTestSupport.giveEmeralds(player, PLENTY);
    final MerchantScreenHandler handler = LocksmithTestSupport.trade(player, villager);

    LocksmithTestSupport.choose(handler, LocksmithTradeGameTest::isGoldLock);
    LocksmithTestSupport.shiftClickTheResult(handler, player);
    player.closeHandledScreen();

    final UUID id = idOfTheLock(player, LockMetal.GOLD);
    context.assertTrue(
        LocksmithTestSupport.carried(player, LockItems.lock(LockMetal.GOLD)) == 1,
        "One shift click should buy one lock");
    context.assertTrue(
        LocksmithTestSupport.carried(player, LockItems.key(LockMetal.GOLD)) == 1,
        "One shift click should give one key");
    context.assertTrue(
        LockTestSupport.keysMatching(player, id) == 1, "The key should fit the bought lock");
    context.assertTrue(
        LocksmithTestSupport.carried(player, Items.EMERALD) == PLENTY - GOLD_LOCK_PRICE,
        "One lock should cost one price");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void clickingTheResultGivesTheSameDeal(TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BUYER);
    final VillagerEntity villager =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.APPRENTICE);
    LocksmithTestSupport.giveEmeralds(player, PLENTY);
    final MerchantScreenHandler handler = LocksmithTestSupport.trade(player, villager);

    LocksmithTestSupport.choose(handler, LocksmithTradeGameTest::isGoldLock);
    LocksmithTestSupport.clickTheResult(handler, player);
    final ItemStack held = handler.getCursorStack();
    final UUID id =
        LockIdentity.of(held)
            .orElseThrow(() -> new IllegalStateException("A bought lock should have an id"));

    context.assertTrue(held.getItem() instanceof LockItem, "The lock should be on the cursor");
    context.assertTrue(
        LocksmithTestSupport.carried(player, LockItems.key(LockMetal.GOLD)) == 1,
        "Taking the lock should give one key");
    context.assertTrue(
        LockTestSupport.keysMatching(player, id) == 1, "The key should fit the bought lock");
    player.closeHandledScreen();
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void twoBuyersInOneTickNeverShareAnId(TestContext context) {
    final ServerPlayerEntity first = AdvancementTestSupport.survivorAt(context, BUYER);
    final ServerPlayerEntity second = AdvancementTestSupport.survivorAt(context, OTHER_BUYER);
    final VillagerEntity sameStock =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.APPRENTICE);
    LocksmithTestSupport.giveEmeralds(first, PLENTY);
    LocksmithTestSupport.giveEmeralds(second, PLENTY);

    for (final ServerPlayerEntity buyer : List.of(first, second)) {
      final MerchantScreenHandler handler = LocksmithTestSupport.trade(buyer, sameStock);
      LocksmithTestSupport.choose(handler, LocksmithTradeGameTest::isGoldLock);
      LocksmithTestSupport.shiftClickTheResult(handler, buyer);
      buyer.closeHandledScreen();
    }

    context.assertFalse(
        idOfTheLock(first, LockMetal.GOLD).equals(idOfTheLock(second, LockMetal.GOLD)),
        "Two buyers of one offer should get different locks");
    AdvancementTestSupport.leave(context, first);
    ConnectedTestPlayer.finish(context, second);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void twoBuyersAtTwoStallsKeepEveryItemAccountedFor(TestContext context) {
    final ServerPlayerEntity first = AdvancementTestSupport.survivorAt(context, BUYER);
    final ServerPlayerEntity second = AdvancementTestSupport.survivorAt(context, OTHER_BUYER);
    final VillagerEntity one =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.APPRENTICE);
    final VillagerEntity other =
        LocksmithTestSupport.locksmith(context, OTHER_STALL, LocksmithTrades.APPRENTICE);
    LocksmithTestSupport.giveEmeralds(first, PLENTY);
    LocksmithTestSupport.giveEmeralds(second, PLENTY);
    final MerchantScreenHandler firstTrade = LocksmithTestSupport.trade(first, one);
    final MerchantScreenHandler secondTrade = LocksmithTestSupport.trade(second, other);

    LocksmithTestSupport.choose(firstTrade, LocksmithTradeGameTest::isGoldLock);
    LocksmithTestSupport.choose(secondTrade, LocksmithTradeGameTest::isGoldLock);
    LocksmithTestSupport.shiftClickTheResult(firstTrade, first);
    LocksmithTestSupport.shiftClickTheResult(secondTrade, second);
    first.closeHandledScreen();
    second.closeHandledScreen();

    for (final ServerPlayerEntity buyer : List.of(first, second)) {
      context.assertTrue(
          LocksmithTestSupport.carried(buyer, LockItems.lock(LockMetal.GOLD)) == 1
              && LocksmithTestSupport.carried(buyer, LockItems.key(LockMetal.GOLD)) == 1
              && LocksmithTestSupport.carried(buyer, Items.EMERALD) == PLENTY - GOLD_LOCK_PRICE,
          "Each buyer should end with one lock, one key, and one price paid");
    }
    AdvancementTestSupport.leave(context, first);
    ConnectedTestPlayer.finish(context, second);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aFullInventoryRefusesTheLockAndGivesNoKey(TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BUYER);
    final VillagerEntity villager =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.APPRENTICE);
    LocksmithTestSupport.giveEmeralds(player, PLENTY);
    final MerchantScreenHandler handler = LocksmithTestSupport.trade(player, villager);
    LocksmithTestSupport.choose(handler, LocksmithTradeGameTest::isGoldLock);
    for (int slot = 0; slot < player.getInventory().main.size(); slot++) {
      if (player.getInventory().main.get(slot).isEmpty()) {
        player.getInventory().main.set(slot, new ItemStack(Items.COBBLESTONE));
      }
    }

    LocksmithTestSupport.shiftClickTheResult(handler, player);

    context.assertTrue(
        LocksmithTestSupport.carried(player, LockItems.key(LockMetal.GOLD)) == 0,
        "A refused lock should give no key");
    context.assertTrue(
        villager.getOffers().stream().noneMatch(offer -> offer.getUses() > 0),
        "A refused lock should not use the offer");
    player.getInventory().clear();
    player.closeHandledScreen();
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aSpareKeyCopiesAnyMetalAndTheOwnerKeepsTheirKey(TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BUYER);
    final VillagerEntity villager =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.NOVICE);
    LocksmithTestSupport.giveEmeralds(player, PLENTY);
    player
        .getInventory()
        .insertStack(LockTestSupport.key(LockMetal.DIAMOND, LockTestSupport.FIRST));
    final MerchantScreenHandler handler = LocksmithTestSupport.trade(player, villager);

    LocksmithTestSupport.choose(handler, sold -> sold.isOf(LockItems.key(LockMetal.IRON)));
    final ItemStack shown = handler.getSlot(LocksmithTestSupport.OUTPUT_SLOT).getStack();
    context.assertTrue(
        shown.isOf(LockItems.key(LockMetal.DIAMOND))
            && LockIdentity.matches(shown, LockTestSupport.FIRST),
        "The result should show a copy of the key in the slot, not the iron key on the offer");
    LocksmithTestSupport.shiftClickTheResult(handler, player);
    player.closeHandledScreen();

    context.assertTrue(
        LockTestSupport.keysMatching(player, LockTestSupport.FIRST) == 2,
        "The owner should end with their key and exactly one copy");
    context.assertTrue(
        LocksmithTestSupport.carried(player, LockItems.key(LockMetal.DIAMOND)) == 2,
        "The copy should be the same metal");
    context.assertTrue(
        LocksmithTestSupport.carried(player, Items.EMERALD) == PLENTY - COPY_PRICE,
        "One copy should cost one price");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aCutKeyOpensTheSameLockForItsNewOwner(TestContext context) {
    final ServerPlayerEntity owner = AdvancementTestSupport.survivorAt(context, BUYER);
    final ServerPlayerEntity friend = AdvancementTestSupport.survivorAt(context, OTHER_BUYER);
    final VillagerEntity villager =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.NOVICE);
    LocksmithTestSupport.giveEmeralds(owner, PLENTY);
    owner.getInventory().insertStack(LockTestSupport.key(LockMetal.GOLD, LockTestSupport.FIRST));
    final MerchantScreenHandler handler = LocksmithTestSupport.trade(owner, villager);

    LocksmithTestSupport.choose(handler, sold -> sold.isOf(LockItems.key(LockMetal.IRON)));
    LocksmithTestSupport.clickTheResult(handler, owner);
    friend.getInventory().insertStack(handler.getCursorStack().copy());
    handler.setCursorStack(ItemStack.EMPTY);
    owner.closeHandledScreen();

    context.assertTrue(
        KeyAccess.hasAccess(friend, LockTestSupport.FIRST), "The copy should open the same lock");
    context.assertTrue(
        KeyAccess.hasAccess(owner, LockTestSupport.FIRST), "The owner should still have a key");
    AdvancementTestSupport.leave(context, owner);
    ConnectedTestPlayer.finish(context, friend);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void anUncutKeyCannotBeCopied(TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BUYER);
    final VillagerEntity villager =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.NOVICE);
    LocksmithTestSupport.giveEmeralds(player, PLENTY);
    player.getInventory().insertStack(new ItemStack(LockItems.key(LockMetal.IRON)));
    final MerchantScreenHandler handler = LocksmithTestSupport.trade(player, villager);

    LocksmithTestSupport.choose(handler, sold -> sold.isOf(LockItems.key(LockMetal.IRON)));

    context.assertTrue(
        handler.getSlot(LocksmithTestSupport.OUTPUT_SLOT).getStack().isEmpty(),
        "A key cut to no lock has nothing to copy");
    player.closeHandledScreen();
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void keyCopyingFollowsItsSettingsWhenATradeOpens(TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BUYER);
    final VillagerEntity villager =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.NOVICE);

    TestSettings.of(LocksmithConfig.KEY_COPY_ENABLED, false)
        .during(
            context,
            () -> {
              LocksmithTestSupport.trade(player, villager);
              context.assertFalse(
                  villager.getOffers().stream().anyMatch(LocksmithTradeGameTest::cutsKeys),
                  "Key copying off should leave no row");
              player.closeHandledScreen();
            });
    TestSettings.of(LocksmithConfig.KEY_COPY_EMERALDS, 5)
        .during(
            context,
            () -> {
              LocksmithTestSupport.trade(player, villager);
              context.assertTrue(
                  villager.getOffers().stream()
                      .filter(LocksmithTradeGameTest::cutsKeys)
                      .allMatch(offer -> offer.getOriginalFirstBuyItem().getCount() == 5),
                  "A new price should show on the next trade");
              player.closeHandledScreen();
            });
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void tradingEarnsTheLocksmithAdvancementsByLevel(TestContext context) {
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, BUYER);
    final VillagerEntity novice =
        LocksmithTestSupport.locksmith(context, STALL, LocksmithTrades.NOVICE);
    final VillagerEntity master =
        LocksmithTestSupport.locksmith(context, OTHER_STALL, LocksmithTrades.MASTER);
    player.getInventory().insertStack(new ItemStack(Items.IRON_NUGGET, PLENTY));
    player.getInventory().insertStack(new ItemStack(Items.DIAMOND, PLENTY));

    final MerchantScreenHandler first = LocksmithTestSupport.trade(player, novice);
    LocksmithTestSupport.choose(first, sold -> sold.isOf(Items.EMERALD));
    LocksmithTestSupport.shiftClickTheResult(first, player);
    player.closeHandledScreen();
    context.assertTrue(
        AdvancementTestSupport.earned(context, player, "trade_secrets"),
        "Any trade with a locksmith should earn Trade Secrets");
    context.assertFalse(
        AdvancementTestSupport.earned(context, player, "master_craftsman"),
        "A novice should not earn Master Craftsman");

    final MerchantScreenHandler second = LocksmithTestSupport.trade(player, master);
    LocksmithTestSupport.choose(second, sold -> sold.isOf(Items.EMERALD));
    LocksmithTestSupport.shiftClickTheResult(second, player);
    player.closeHandledScreen();
    context.assertTrue(
        AdvancementTestSupport.earned(context, player, "master_craftsman"),
        "A diamond sold to a master should earn Master Craftsman");
    ConnectedTestPlayer.finish(context, player);
  }

  private static boolean cutsKeys(final TradeOffer offer) {
    return KeyCutting.isCuttingOffer(offer);
  }
}
