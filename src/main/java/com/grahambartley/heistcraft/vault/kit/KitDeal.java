package com.grahambartley.heistcraft.vault.kit;

import java.util.Optional;

public record KitDeal(KitItem item, Optional<SurveyTarget> survey, int emeralds, int stock) {

  static KitDeal tool(final KitItem item, final int emeralds, final int stock) {
    return new KitDeal(item, Optional.empty(), emeralds, stock);
  }

  static KitDeal surveyOf(final SurveyTarget target, final int emeralds, final int stock) {
    return new KitDeal(KitItem.SURVEY_MAP, Optional.of(target), emeralds, stock);
  }
}
