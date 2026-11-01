package com.grahambartley.moredoors.vault.kit;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.locksmith.LocksmithTrades;
import com.grahambartley.moredoors.vault.VaultType;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradedItem;

public final class HeistKitOffers {

  private static final int XP = 30;
  private static final float PRICE_MULTIPLIER = 0.05f;

  private HeistKitOffers() {}

  public static void settle(final VillagerEntity locksmith) {
    if (locksmith.getVillagerData().getLevel() < LocksmithTrades.MASTER) {
      return;
    }
    final TradeOfferList offers = locksmith.getOffers();
    final MoreDoorsConfig config = ServerConfigHolder.current();
    final List<KitDeal> deals = HeistKitPlan.deals(config.vaults(), config.fence());
    offers.removeIf(
        offer ->
            VaultKit.isKit(offer.getSellItem())
                && deals.stream().noneMatch(deal -> sells(offer, deal)));
    for (final KitDeal deal : deals) {
      if (offers.stream().noneMatch(offer -> sells(offer, deal))) {
        offers.add(offer(deal));
      }
    }
  }

  private static boolean sells(final TradeOffer offer, final KitDeal deal) {
    final ItemStack sold = offer.getSellItem();
    return sold.isOf(VaultKit.item(deal.item()))
        && (deal.survey().isEmpty() || deal.survey().equals(surveyOf(sold)));
  }

  private static Optional<VaultType> surveyOf(final ItemStack stack) {
    return Optional.ofNullable(stack.get(VaultKit.surveyTarget()));
  }

  private static TradeOffer offer(final KitDeal deal) {
    final ItemStack sold = new ItemStack(VaultKit.item(deal.item()));
    deal.survey().ifPresent(type -> sold.set(VaultKit.surveyTarget(), type));
    return new TradeOffer(
        new TradedItem(Items.EMERALD, deal.emeralds()), sold, deal.stock(), XP, PRICE_MULTIPLIER);
  }
}
