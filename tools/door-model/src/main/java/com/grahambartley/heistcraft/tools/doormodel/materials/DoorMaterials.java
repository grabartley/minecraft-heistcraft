package com.grahambartley.heistcraft.tools.doormodel.materials;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DoorMaterials {

  public static final Map<String, String> PANELS =
      Map.of("saloon_door", "block/jungle_planks", "vault_door", "block/iron_block");

  public static final List<String> DYES =
      List.of(
          "white",
          "orange",
          "magenta",
          "light_blue",
          "yellow",
          "lime",
          "pink",
          "gray",
          "light_gray",
          "cyan",
          "purple",
          "blue",
          "brown",
          "green",
          "red",
          "black");

  public static final Set<String> BORDERED = bordered();

  public static final String GLASS = "@v:block/glass";
  public static final String GLINT_LONG = "@v:block/glass[2,2,5,5]^";
  public static final String GLINT_SHORT = "@v:block/glass[12,12,14,14]^";

  private DoorMaterials() {}

  public static String panel(final String style) {
    final String panel = PANELS.get(style);
    if (panel == null) {
      throw new IllegalArgumentException("No panel material for " + style);
    }
    return "minecraft:" + panel;
  }

  private static Set<String> bordered() {
    final Set<String> names = new LinkedHashSet<>();
    for (final String name :
        List.of(
            "copper_block",
            "cut_sandstone",
            "diamond_block",
            "exposed_copper",
            "glass",
            "gold_block",
            "iron_block",
            "netherite_block",
            "oxidized_copper",
            "polished_blackstone",
            "polished_deepslate",
            "polished_tuff",
            "quartz_block_side",
            "sea_lantern",
            "weathered_copper")) {
      names.add("minecraft:block/" + name);
    }
    for (final String dye : DYES) {
      names.add("minecraft:block/" + dye + "_stained_glass");
    }
    return Set.copyOf(names);
  }
}
