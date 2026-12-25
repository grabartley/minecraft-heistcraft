package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.text.Text;

public final class VaultKitInfo {

  private static final String KEY_PREFIX = "heistcraft.info.";

  private VaultKitInfo() {}

  public static List<RecipeViewerInfo> forShippedItems() {
    return List.of(
        page(
            "survey_map",
            VaultKit.surveyMap(),
            Text.translatable(KEY_PREFIX + "survey_map.source"),
            Text.translatable(KEY_PREFIX + "survey_map.use"),
            Text.translatable(KEY_PREFIX + "survey_map.limits")),
        page(
            "stethoscope",
            VaultKit.stethoscope(),
            Text.translatable(KEY_PREFIX + "stethoscope.use"),
            Text.translatable(KEY_PREFIX + "stethoscope.source")),
        page(
            "rope_cutters",
            VaultKit.ropeCutters(),
            Text.translatable(KEY_PREFIX + "rope_cutters.use"),
            Text.translatable(KEY_PREFIX + "rope_cutters.source")),
        page(
            "thermal_drill",
            VaultKit.thermalDrill(),
            Text.translatable(KEY_PREFIX + "thermal_drill.use", VaultConfig.DEFAULT.drillSeconds()),
            Text.translatable(KEY_PREFIX + "thermal_drill.defend"),
            Text.translatable(KEY_PREFIX + "thermal_drill.limits"),
            Text.translatable(KEY_PREFIX + "thermal_drill.source")));
  }

  private static RecipeViewerInfo page(final String name, final Item item, final Text... lines) {
    return new RecipeViewerInfo(name, item, List.of(lines));
  }
}
