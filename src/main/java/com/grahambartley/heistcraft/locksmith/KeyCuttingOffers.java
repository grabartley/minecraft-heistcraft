package com.grahambartley.heistcraft.locksmith;

import com.grahambartley.heistcraft.config.LocksmithConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradedItem;

public final class KeyCuttingOffers {

  private static final int STOCK = 12;
  private static final int XP = 2;
  private static final float PRICE_MULTIPLIER = 0.05f;
  private static final int ROW = 2;

  private KeyCuttingOffers() {}

  public static void settle(final TradeOfferList offers) {
    final LocksmithConfig config = ServerConfigHolder.current().locksmith();
    final OptionalInt row =
        IntStream.range(0, offers.size())
            .filter(index -> KeyCutting.isCuttingOffer(offers.get(index)))
            .findFirst();
    final OptionalInt price =
        row.isPresent()
            ? OptionalInt.of(offers.get(row.getAsInt()).getOriginalFirstBuyItem().getCount())
            : OptionalInt.empty();
    switch (KeyCuttingPlan.of(config.keyCopyEnabled(), config.keyCopyEmeralds(), price)) {
      case ADD -> offers.add(Math.min(ROW, offers.size()), offer(config.keyCopyEmeralds(), 0));
      case REMOVE -> offers.remove(row.getAsInt());
      case REPRICE ->
          offers.set(
              row.getAsInt(),
              offer(config.keyCopyEmeralds(), offers.get(row.getAsInt()).getUses()));
      case KEEP -> {}
    }
  }

  private static TradeOffer offer(final int emeralds, final int uses) {
    return new TradeOffer(
        new TradedItem(Items.EMERALD, emeralds),
        Optional.of(new TradedItem(LockItems.key(LockMetal.IRON))),
        new ItemStack(LockItems.key(LockMetal.IRON)),
        uses,
        STOCK,
        XP,
        PRICE_MULTIPLIER);
  }
}
