package com.grahambartley.moredoors.vault.kit;

import com.grahambartley.moredoors.vault.VaultType;
import java.util.Optional;

public record KitDeal(KitItem item, Optional<VaultType> survey, int emeralds, int stock) {

  static KitDeal tool(final KitItem item, final int emeralds, final int stock) {
    return new KitDeal(item, Optional.empty(), emeralds, stock);
  }

  static KitDeal surveyOf(final VaultType type, final int emeralds, final int stock) {
    return new KitDeal(KitItem.SURVEY_MAP, Optional.of(type), emeralds, stock);
  }
}
