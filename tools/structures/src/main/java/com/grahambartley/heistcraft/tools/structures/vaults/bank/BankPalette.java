package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

record BankPalette(
    String wall,
    String pillar,
    String smooth,
    String trim,
    String stairs,
    String slab,
    String base,
    String roof,
    String floor2,
    String door,
    String yard,
    String staff,
    String rug) {

  static final Map<String, BankPalette> BIOMES = biomes();

  private static Map<String, BankPalette> biomes() {
    final Map<String, BankPalette> biomes = new LinkedHashMap<>();
    biomes.put(
        "plains",
        new BankPalette(
            "quartz_bricks",
            "quartz_pillar",
            "smooth_quartz",
            "yellow_terracotta",
            "quartz_stairs",
            "quartz_slab",
            "polished_diorite",
            "yellow_terracotta",
            "polished_andesite",
            "dark_oak_door",
            "stone_bricks",
            "spruce",
            "green_carpet"));
    biomes.put(
        "desert",
        new BankPalette(
            "smooth_sandstone",
            "quartz_pillar",
            "cut_sandstone",
            "orange_terracotta",
            "smooth_sandstone_stairs",
            "smooth_sandstone_slab",
            "chiseled_sandstone",
            "orange_terracotta",
            "smooth_quartz",
            "acacia_door",
            "cut_sandstone",
            "birch",
            "blue_carpet"));
    biomes.put(
        "savanna",
        new BankPalette(
            "white_terracotta",
            "quartz_pillar",
            "smooth_quartz",
            "orange_terracotta",
            "quartz_stairs",
            "quartz_slab",
            "polished_granite",
            "orange_terracotta",
            "polished_granite",
            "acacia_door",
            "polished_granite",
            "acacia",
            "brown_carpet"));
    return Collections.unmodifiableMap(biomes);
  }
}
