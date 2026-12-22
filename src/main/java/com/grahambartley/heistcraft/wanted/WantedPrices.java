package com.grahambartley.heistcraft.wanted;

import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;

public final class WantedPrices {

  private static final int MARKUP_PERCENT = 50;
  private static final int WHOLE_PERCENT = 100;

  private WantedPrices() {}

  public static void raise(final TradeOfferList offers) {
    for (final TradeOffer offer : offers) {
      offer.increaseSpecialPrice(markup(offer.getDisplayedFirstBuyItem().getCount()));
    }
  }

  static int markup(final int price) {
    return Math.ceilDiv(price * MARKUP_PERCENT, WHOLE_PERCENT);
  }
}
