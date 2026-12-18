package com.grahambartley.heistcraft.fence;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.mixin.VillagerRestockAccessor;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.kit.SurveyTarget;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import java.util.List;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;

public final class FenceOffers {

  private static final long RESTOCK_TICKS = 24000L;
  private static final float PRICE_MULTIPLIER = 0.0f;

  private FenceOffers() {}

  public static void settle(final VillagerEntity fence) {
    if (fence.hasCustomer()) {
      return;
    }
    final HeistCraftConfig config = ServerConfigHolder.current();
    final List<FenceDeal> deals =
        FencePlan.deals(
            fence.getVillagerData().getLevel(),
            config.vaults(),
            config.fence(),
            VaultTypes.all(fence.getWorld().getRegistryManager()));
    final TradeOfferList offers = fence.getOffers();
    final List<TradeOffer> wanted =
        deals.stream()
            .map(
                deal ->
                    offer(deal, FencePlan.stolenMoneyRuleHolds(config.vaults(), config.fence())))
            .toList();
    offers.removeIf(offer -> wanted.stream().noneMatch(want -> same(offer, want)));
    for (final TradeOffer want : wanted) {
      if (offers.stream().noneMatch(offer -> same(offer, want))) {
        offers.add(want);
      }
    }
    final long now = fence.getWorld().getTime();
    if (now - ((VillagerRestockAccessor) fence).heistCraft$lastRestock() >= RESTOCK_TICKS) {
      fence.restock();
    }
  }

  private static boolean same(final TradeOffer offer, final TradeOffer want) {
    return ItemStack.areItemsAndComponentsEqual(offer.getSellItem(), want.getSellItem())
        && offer.getMerchantExperience() == want.getMerchantExperience()
        && offer.getFirstBuyItem().count() == want.getFirstBuyItem().count()
        && offer.getFirstBuyItem().components().equals(want.getFirstBuyItem().components());
  }

  private static TradeOffer offer(final FenceDeal deal, final boolean stolenOnly) {
    final ItemStack sold = sold(deal);
    return new TradeOffer(
        StolenMoney.price(Items.EMERALD, deal.emeralds(), stolenOnly),
        sold,
        deal.stock(),
        deal.xp(),
        PRICE_MULTIPLIER);
  }

  private static ItemStack sold(final FenceDeal deal) {
    final ItemStack stack = new ItemStack(item(deal.good()), deal.count());
    deal.survey()
        .map(SurveyTarget::of)
        .ifPresent(target -> stack.set(VaultKit.surveyTarget(), target));
    return stack;
  }

  private static Item item(final FenceGood good) {
    return switch (good) {
      case LAUNDERED_EMERALDS -> Items.EMERALD;
      case ROPE_CUTTERS -> VaultKit.ropeCutters();
      case STEEL_PICK -> LockItems.steelPick();
      case MASTER_PICK -> LockItems.masterPick();
      case THERMAL_DRILL -> VaultKit.thermalDrill();
      case LOCK_OIL -> Fences.lockOil();
      case SOFT_BOOTS -> Fences.softBoots();
      case MANACLES -> Fences.manacles();
      case SIGNET -> Fences.signet();
      case SURVEY_MAP -> VaultKit.surveyMap();
      case NOISEMAKER -> HeistGear.noisemaker();
      case HEIST_MASK -> HeistGear.heistMask();
      case CROWBAR -> HeistGear.crowbar();
      case GRAPPLING_HOOK -> HeistGear.grapplingHook();
      case CHEST_RIG -> HeistGear.chestRig();
      case SADDLEBAGS -> HeistGear.saddlebags();
      case WAX_TABLET -> HeistGear.waxTablet();
      case BREACHING_CHARGE -> HeistGear.breachingCharge();
      case CALTROPS -> HeistGear.caltrops();
      case WIRE_KIT -> HeistGear.wireKit();
    };
  }
}
