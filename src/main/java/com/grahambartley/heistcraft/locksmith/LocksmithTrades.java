package com.grahambartley.heistcraft.locksmith;

import com.grahambartley.heistcraft.knock.Doorbells;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOffers;
import net.minecraft.village.TradedItem;

public final class LocksmithTrades {

  public static final int NOVICE = 1;
  public static final int APPRENTICE = 2;
  public static final int JOURNEYMAN = 3;
  public static final int EXPERT = 4;
  public static final int MASTER = 5;

  private static final float PRICE_MULTIPLIER = 0.05f;
  private static final int LOCK_STOCK = 8;
  private static final int BUYING_STOCK = 16;
  private static final int NOVICE_XP = 2;
  private static final int APPRENTICE_XP = 10;
  private static final int JOURNEYMAN_XP = 20;
  private static final int EXPERT_XP = 30;
  private static final int MASTER_XP = 30;

  private LocksmithTrades() {}

  public static void register() {
    TradeOfferHelper.registerVillagerOffers(
        Locksmiths.profession(),
        NOVICE,
        factories ->
            factories.addAll(
                List.of(
                    sells(LockItems::lockpick, 2, 1, 12, NOVICE_XP),
                    sells(LockItems::keyring, 1, 4, 6, NOVICE_XP),
                    buys(Items.IRON_NUGGET, 18, NOVICE_XP))));
    TradeOfferHelper.registerVillagerOffers(
        Locksmiths.profession(),
        APPRENTICE,
        factories ->
            factories.addAll(
                List.of(
                    sellsLock(LockMetal.GOLD, 4, APPRENTICE_XP),
                    sellsLock(LockMetal.COPPER, 3, APPRENTICE_XP),
                    buys(Items.COPPER_INGOT, 4, APPRENTICE_XP))));
    TradeOfferHelper.registerVillagerOffers(
        Locksmiths.profession(),
        JOURNEYMAN,
        factories ->
            factories.addAll(
                List.of(
                    sellsLock(LockMetal.IRON, 8, JOURNEYMAN_XP),
                    buys(Items.GOLD_INGOT, 3, JOURNEYMAN_XP))));
    TradeOfferHelper.registerVillagerOffers(
        Locksmiths.profession(),
        EXPERT,
        factories ->
            factories.addAll(
                List.of(
                    sellsLock(LockMetal.DIAMOND, 24, EXPERT_XP),
                    sells(Doorbells::item, 1, 6, 6, EXPERT_XP),
                    buys(Items.TRIPWIRE_HOOK, 4, EXPERT_XP))));
    TradeOfferHelper.registerVillagerOffers(
        Locksmiths.profession(),
        MASTER,
        factories -> factories.add(buys(Items.DIAMOND, 1, MASTER_XP)));
  }

  private static TradeOffers.Factory sellsLock(
      final LockMetal metal, final int emeralds, final int xp) {
    return sells(() -> LockItems.lock(metal), 1, emeralds, LOCK_STOCK, xp);
  }

  private static TradeOffers.Factory sells(
      final Supplier<? extends Item> item,
      final int count,
      final int emeralds,
      final int stock,
      final int xp) {
    return (entity, random) ->
        new TradeOffer(
            new TradedItem(Items.EMERALD, emeralds),
            new ItemStack(item.get(), count),
            stock,
            xp,
            PRICE_MULTIPLIER);
  }

  private static TradeOffers.Factory buys(final Item item, final int count, final int xp) {
    return (entity, random) ->
        new TradeOffer(
            new TradedItem(item, count),
            new ItemStack(Items.EMERALD),
            BUYING_STOCK,
            xp,
            PRICE_MULTIPLIER);
  }
}
