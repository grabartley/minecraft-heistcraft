package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.vault.kit.gear.GearSale;
import java.util.Optional;

public record KitDeal(
    KitItem item, Optional<SurveyTarget> survey, Optional<GearSale> gear, int emeralds, int stock) {

  static KitDeal tool(final KitItem item, final int emeralds, final int stock) {
    return new KitDeal(item, Optional.empty(), Optional.empty(), emeralds, stock);
  }

  static KitDeal surveyOf(final SurveyTarget target, final int emeralds, final int stock) {
    return new KitDeal(KitItem.SURVEY_MAP, Optional.of(target), Optional.empty(), emeralds, stock);
  }

  static KitDeal gear(final GearSale sale) {
    return new KitDeal(
        KitItem.HEIST_GEAR, Optional.empty(), Optional.of(sale), sale.emeralds(), GearSale.STOCK);
  }
}
