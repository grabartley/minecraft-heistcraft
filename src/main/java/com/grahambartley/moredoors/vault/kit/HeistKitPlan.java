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
  private static final int STEEL_PICK_EMERALDS = 32;
  private static final int MASTER_PICK_EMERALDS = 64;
  private static final int PICK_STOCK = 2;

  private HeistKitPlan() {}

  public static List<KitDeal> deals(final VaultConfig config) {
    final List<KitDeal> deals = new ArrayList<>();
    if (noFenceCanBeFound(config)) {
      deals.add(KitDeal.tool(KitItem.STEEL_PICK, STEEL_PICK_EMERALDS, PICK_STOCK));
      deals.add(KitDeal.tool(KitItem.MASTER_PICK, MASTER_PICK_EMERALDS, PICK_STOCK));
    }
    if (!config.vaultsEnabled()) {
      return List.copyOf(deals);
    }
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

  public static boolean noFenceCanBeFound(final VaultConfig config) {
    return !config.vaultsEnabled();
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
