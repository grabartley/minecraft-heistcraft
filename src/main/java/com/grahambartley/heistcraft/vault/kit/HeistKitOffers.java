package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.WorldConfig;
import com.grahambartley.heistcraft.locksmith.LocksmithTrades;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.kit.gear.GearSale;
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
    final HeistCraftConfig config = WorldConfig.current();
    final List<KitDeal> deals =
        HeistKitPlan.deals(
            config.vaults(),
            config.fence(),
            config.guns(),
            VaultTypes.all(locksmith.getWorld().getRegistryManager()));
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
    return ItemStack.areItemsEqual(sold, sold(deal))
        && (deal.survey().isEmpty() || deal.survey().equals(surveyOf(sold)));
  }

  private static ItemStack sold(final KitDeal deal) {
    return deal.gear()
        .map(GearSale::stack)
        .orElseGet(() -> new ItemStack(VaultKit.item(deal.item())));
  }

  private static Optional<SurveyTarget> surveyOf(final ItemStack stack) {
    return Optional.ofNullable(stack.get(VaultKit.surveyTarget()));
  }

  private static TradeOffer offer(final KitDeal deal) {
    final ItemStack sold = sold(deal);
    deal.survey().ifPresent(target -> sold.set(VaultKit.surveyTarget(), target));
    return new TradeOffer(
        new TradedItem(Items.EMERALD, deal.emeralds()), sold, deal.stock(), XP, PRICE_MULTIPLIER);
  }
}
