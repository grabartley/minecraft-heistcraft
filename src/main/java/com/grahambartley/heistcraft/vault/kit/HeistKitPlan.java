package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.kit.gear.GearSale;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.registry.RegistryKey;

public final class HeistKitPlan {

  private static final int STETHOSCOPE_EMERALDS = 16;
  private static final int ROPE_CUTTERS_EMERALDS = 12;
  private static final int THERMAL_DRILL_EMERALDS = 48;
  private static final int TOOL_STOCK = 4;
  private static final int DRILL_STOCK = 2;
  private static final int SURVEY_STOCK = 3;
  private static final int HIDEOUT_SURVEY_EMERALDS = 10;
  private static final int STEEL_PICK_EMERALDS = 32;
  private static final int MASTER_PICK_EMERALDS = 64;
  private static final int PICK_STOCK = 2;

  private HeistKitPlan() {}

  public static List<KitDeal> deals(
      final VaultConfig config,
      final FenceConfig fence,
      final GunConfig guns,
      final Map<RegistryKey<VaultType>, VaultType> vaults) {
    final List<KitDeal> deals = new ArrayList<>();
    final boolean noFence = noFenceCanBeFound(config, fence);
    if (noFence) {
      deals.add(KitDeal.tool(KitItem.STEEL_PICK, STEEL_PICK_EMERALDS, PICK_STOCK));
      deals.add(KitDeal.tool(KitItem.MASTER_PICK, MASTER_PICK_EMERALDS, PICK_STOCK));
    }
    if (!config.vaultsEnabled()) {
      return List.copyOf(deals);
    }
    deals.add(KitDeal.tool(KitItem.STETHOSCOPE, STETHOSCOPE_EMERALDS, TOOL_STOCK));
    if (noFence) {
      deals.add(KitDeal.tool(KitItem.ROPE_CUTTERS, ROPE_CUTTERS_EMERALDS, TOOL_STOCK));
    }
    if (noFence && config.drillEnabled()) {
      deals.add(KitDeal.tool(KitItem.THERMAL_DRILL, THERMAL_DRILL_EMERALDS, DRILL_STOCK));
    }
    if (noFence) {
      Arrays.stream(GearSale.values())
          .filter(gear -> gear.isSold(config, guns))
          .map(KitDeal::gear)
          .forEach(deals::add);
    }
    vaults.entrySet().stream()
        .filter(vault -> vault.getValue().generates(config))
        .filter(vault -> noFence || vault.getValue().survey().kitSellsBesideFence())
        .sorted(
            Comparator.comparingInt(
                    (Map.Entry<RegistryKey<VaultType>, VaultType> vault) ->
                        vault.getValue().survey().kitEmeralds())
                .thenComparing(vault -> vault.getKey().getValue()))
        .forEach(
            vault ->
                deals.add(
                    KitDeal.surveyOf(
                        SurveyTarget.of(vault.getKey()),
                        vault.getValue().survey().kitEmeralds(),
                        SURVEY_STOCK)));
    if (!noFence) {
      deals.add(KitDeal.surveyOf(SurveyTarget.HIDEOUT, HIDEOUT_SURVEY_EMERALDS, SURVEY_STOCK));
    }
    return List.copyOf(deals);
  }

  public static boolean noFenceCanBeFound(final VaultConfig config, final FenceConfig fence) {
    return !config.vaultsEnabled() || !fence.fenceEnabled() || fence.hideoutChance() == 0;
  }
}
