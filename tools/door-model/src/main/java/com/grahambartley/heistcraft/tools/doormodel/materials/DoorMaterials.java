package com.grahambartley.heistcraft.tools.doormodel.materials;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DoorMaterials {

  public static final Map<String, String> PANELS =
      Map.ofEntries(
          Map.entry("amethyst_door", "block/amethyst_block"),
          Map.entry("automatic_door", "block/glass"),
          Map.entry("barn_door", "block/mangrove_planks"),
          Map.entry("barred_door", "block/iron_block"),
          Map.entry("bone_door", "block/polished_deepslate"),
          Map.entry("deepslate_door", "block/deepslate"),
          Map.entry("drawbridge_door", "block/spruce_planks"),
          Map.entry("dutch_door", "block/oak_planks"),
          Map.entry("gilded_blackstone_door", "block/polished_blackstone"),
          Map.entry("glass_door", "block/glass"),
          Map.entry("gold_door", "block/gold_block"),
          Map.entry("ice_door", "block/ice"),
          Map.entry("keep_door", "block/dark_oak_planks"),
          Map.entry("mushroom_door", "block/red_mushroom_block"),
          Map.entry("netherite_door", "block/netherite_block"),
          Map.entry("pet_door", "block/oak_planks"),
          Map.entry("portcullis_door", "block/dark_oak_planks"),
          Map.entry("porthole_door", "block/spruce_planks"),
          Map.entry("prismarine_door", "block/prismarine"),
          Map.entry("purpur_door", "block/purpur_block"),
          Map.entry("quartz_door", "block/quartz_block_bottom"),
          Map.entry("roller_shutter_door", "block/iron_block"),
          Map.entry("saloon_door", "block/jungle_planks"),
          Map.entry("sandstone_door", "block/sandstone_top"),
          Map.entry("screen_door", "block/birch_planks"),
          Map.entry("sculk_door", "block/sculk"),
          Map.entry("shoji_door", "block/cherry_planks"),
          Map.entry("tuff_brick_door", "block/tuff_bricks"),
          Map.entry("vault_door", "block/iron_block"),
          Map.entry("windowed_door", "block/oak_planks"),
          Map.entry("wrought_iron_door", "block/anvil"));

  public static final Set<String> TURNED =
      Set.of("barn_door", "dutch_door", "keep_door", "pet_door", "porthole_door", "windowed_door");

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

  public static String panelTexture(final String style, final String seg, final String col) {
    final String panel = PANELS.get(style);
    if (panel != null) {
      return "minecraft:" + panel;
    }
    return "heistcraft:block/" + style + "_" + seg + "_" + col;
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
