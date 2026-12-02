package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

record WaystationPalette(
    String log,
    String planks,
    String stairs,
    String slab,
    String fence,
    String door,
    String trap,
    String roof,
    String roofSlab,
    String base,
    String path,
    String yard) {

  static final Map<String, WaystationPalette> BIOMES = biomes();

  String wood() {
    return slab.endsWith("_slab") ? slab.substring(0, slab.length() - "_slab".length()) : slab;
  }

  private static Map<String, WaystationPalette> biomes() {
    final Map<String, WaystationPalette> biomes = new LinkedHashMap<>();
    biomes.put(
        "plains",
        new WaystationPalette(
            "oak_log",
            "oak_planks",
            "oak_stairs",
            "oak_slab",
            "oak_fence",
            "oak_door",
            "oak_trapdoor",
            "spruce_stairs",
            "spruce_slab",
            "cobblestone",
            "dirt_path",
            "coarse_dirt"));
    biomes.put(
        "taiga",
        new WaystationPalette(
            "spruce_log",
            "spruce_planks",
            "spruce_stairs",
            "spruce_slab",
            "spruce_fence",
            "spruce_door",
            "spruce_trapdoor",
            "dark_oak_stairs",
            "dark_oak_slab",
            "mossy_cobblestone",
            "dirt_path",
            "podzol"));
    biomes.put(
        "meadow",
        new WaystationPalette(
            "spruce_log",
            "birch_planks",
            "birch_stairs",
            "birch_slab",
            "spruce_fence",
            "birch_door",
            "birch_trapdoor",
            "spruce_stairs",
            "spruce_slab",
            "stone_bricks",
            "dirt_path",
            "coarse_dirt"));
    return Collections.unmodifiableMap(biomes);
  }
}
