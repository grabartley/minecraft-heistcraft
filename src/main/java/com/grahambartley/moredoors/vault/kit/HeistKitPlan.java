package com.grahambartley.moredoors.vault.kit;

import com.grahambartley.moredoors.config.VaultConfig;
import com.grahambartley.moredoors.vault.VaultType;
import java.util.ArrayList;
import java.util.List;

public final class HeistKitPlan {

  private static final int STETHOSCOPE_EMERALDS = 16;
  private static final int ROPE_CUTTERS_EMERALDS = 12;
  private static final int THERMAL_DRILL_EMERALDS = 48;
  private static final int TOOL_STOCK = 4;
  private static final int DRILL_STOCK = 2;
  private static final int SURVEY_STOCK = 3;

  private HeistKitPlan() {}

  public static List<KitDeal> deals(final VaultConfig config) {
    if (!config.vaultsEnabled()) {
      return List.of();
    }
    final List<KitDeal> deals = new ArrayList<>();
    deals.add(KitDeal.tool(KitItem.STETHOSCOPE, STETHOSCOPE_EMERALDS, TOOL_STOCK));
    deals.add(KitDeal.tool(KitItem.ROPE_CUTTERS, ROPE_CUTTERS_EMERALDS, TOOL_STOCK));
    if (config.drillEnabled()) {
      deals.add(KitDeal.tool(KitItem.THERMAL_DRILL, THERMAL_DRILL_EMERALDS, DRILL_STOCK));
    }
    for (final VaultType type : VaultType.values()) {
      if (type.generates(config)) {
        deals.add(KitDeal.surveyOf(type, surveyPrice(type), SURVEY_STOCK));
      }
    }
    return List.copyOf(deals);
  }

  static int surveyPrice(final VaultType type) {
    return switch (type) {
      case WAYSTATION -> 8;
      case CUSTOMS_HOUSE -> 12;
      case MINT -> 16;
      case BANK -> 24;
      case DEEP_RESERVE -> 28;
      case BLACK_TREASURY -> 32;
    };
  }
}
