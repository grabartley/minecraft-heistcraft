package com.grahambartley.heistcraft.locksmith;

import com.grahambartley.heistcraft.lock.KeyCopyingRecipe;
import com.grahambartley.heistcraft.lock.KeyItem;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.MatchingKey;
import java.util.List;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;

public final class KeyCutting {

  public static final int EMERALD_SLOT = 0;
  public static final int KEY_SLOT = 1;

  private KeyCutting() {}

  public static boolean isCuttingOffer(final TradeOffer offer) {
    return offer.getSellItem().getItem() instanceof KeyItem
        && LockIdentity.of(offer.getSellItem()).isEmpty()
        && offer
            .getSecondBuyItem()
            .filter(key -> key.item().value() instanceof KeyItem)
            .isPresent();
  }

  public static boolean accepts(
      final TradeOffer offer, final ItemStack payment, final ItemStack key) {
    final TradedItem price = offer.getFirstBuyItem();
    return price.matches(payment)
        && payment.getCount() >= offer.getDisplayedFirstBuyItem().getCount()
        && KeyCopyingRecipe.isCopyable(key);
  }

  public static boolean spend(
      final TradeOffer offer, final ItemStack payment, final ItemStack key) {
    if (!accepts(offer, payment, key)) {
      return false;
    }
    payment.decrement(offer.getDisplayedFirstBuyItem().getCount());
    return true;
  }

  public static ItemStack copyOf(final ItemStack first, final ItemStack second) {
    final ItemStack original = KeyCopyingRecipe.isCopyable(first) ? first : second;
    if (!KeyCopyingRecipe.isCopyable(original) || !(original.getItem() instanceof KeyItem key)) {
      return ItemStack.EMPTY;
    }
    return LockIdentity.of(original)
        .map(id -> MatchingKey.cut(key.metal(), id))
        .orElse(ItemStack.EMPTY);
  }

  public static void offerTheKeySlot(final Inventory trade, final List<Slot> playerSlots) {
    if (!trade.getStack(KEY_SLOT).isEmpty()) {
      return;
    }
    for (final Slot slot : playerSlots) {
      if (KeyCopyingRecipe.isCopyable(slot.getStack())) {
        trade.setStack(KEY_SLOT, slot.getStack());
        slot.setStack(ItemStack.EMPTY);
        return;
      }
    }
  }
}
