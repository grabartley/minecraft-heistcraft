package com.grahambartley.heistcraft.wanted;

import net.minecraft.util.math.MathHelper;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;

public final class WantedPrices {

  private static final int MARKUP_PERCENT = 50;
  private static final int WHOLE_PERCENT = 100;

  private WantedPrices() {}

  public static void raise(final TradeOfferList offers) {
    for (final TradeOffer offer : offers) {
      final int asked = shown(offer);
      offer.setSpecialPrice(asked + markup(asked) - beforeSpecialPrice(offer));
    }
  }

  private static int shown(final TradeOffer offer) {
    return offer.getDisplayedFirstBuyItem().getCount();
  }

  private static int beforeSpecialPrice(final TradeOffer offer) {
    final int listed = offer.getFirstBuyItem().count();
    final float demand = listed * offer.getDemandBonus() * offer.getPriceMultiplier();
    return listed + Math.max(0, MathHelper.floor(demand));
  }

  static int markup(final int price) {
    return Math.ceilDiv(price * MARKUP_PERCENT, WHOLE_PERCENT);
  }
}
