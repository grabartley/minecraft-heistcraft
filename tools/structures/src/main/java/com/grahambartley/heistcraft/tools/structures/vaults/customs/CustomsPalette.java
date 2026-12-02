package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

record CustomsPalette(
    String base,
    String baseWall,
    String baseStairs,
    String wall,
    String wood,
    String log,
    String stairs,
    String slab,
    String fence,
    String door,
    String trapdoor) {

  static final Map<String, CustomsPalette> GROUPS = groups();

  String woodName() {
    return slab.endsWith("_slab") ? slab.substring(0, slab.length() - "_slab".length()) : slab;
  }

  private static Map<String, CustomsPalette> groups() {
    final Map<String, CustomsPalette> groups = new LinkedHashMap<>();
    groups.put(
        "temperate",
        new CustomsPalette(
            "stone_bricks",
            "stone_brick_wall",
            "stone_brick_stairs",
            "bricks",
            "oak_planks",
            "oak_log",
            "oak_stairs",
            "oak_slab",
            "oak_fence",
            "oak_door",
            "oak_trapdoor"));
    groups.put(
        "cold",
        new CustomsPalette(
            "deepslate_bricks",
            "deepslate_brick_wall",
            "deepslate_brick_stairs",
            "spruce_planks",
            "spruce_planks",
            "spruce_log",
            "spruce_stairs",
            "spruce_slab",
            "spruce_fence",
            "spruce_door",
            "spruce_trapdoor"));
    return Collections.unmodifiableMap(groups);
  }
}
