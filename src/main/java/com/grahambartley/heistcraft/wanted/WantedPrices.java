package com.grahambartley.heistcraft.wanted;

import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;

public final class WantedPrices {

  private static final int MARKUP_PERCENT = 50;
  private static final int WHOLE_PERCENT = 100;

  private WantedPrices() {}

  public static void raise(final TradeOfferList offers) {
    for (final TradeOffer offer : offers) {
      final int asked = shown(offer);
      offer.clearSpecialPrice();
      offer.setSpecialPrice(asked + markup(asked) - shown(offer));
    }
  }

  private static int shown(final TradeOffer offer) {
    return offer.getDisplayedFirstBuyItem().getCount();
  }

  static int markup(final int price) {
    return Math.ceilDiv(price * MARKUP_PERCENT, WHOLE_PERCENT);
  }
}
