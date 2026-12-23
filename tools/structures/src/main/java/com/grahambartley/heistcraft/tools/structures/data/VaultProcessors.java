package com.grahambartley.heistcraft.tools.structures.data;

import com.grahambartley.heistcraft.tools.structures.data.WorldgenData.Rule;

final class VaultProcessors {

  private VaultProcessors() {}

  static void write(final WorldgenData data) {
    data.processors(
        "weathered_masonry",
        new Rule("stone_bricks", "cracked_stone_bricks", .12),
        new Rule("stone_bricks", "mossy_stone_bricks", .1),
        new Rule("cobblestone", "mossy_cobblestone", .2));
    data.processors(
        "worn_road",
        new Rule("dirt_path", "coarse_dirt", .15),
        new Rule("dirt_path", "gravel", .08));
    data.processors(
        "tidewashed",
        new Rule("stone_bricks", "mossy_stone_bricks", .25),
        new Rule("stone_bricks", "cracked_stone_bricks", .1),
        new Rule("cobblestone", "mossy_cobblestone", .3));
    data.processors(
        "salt_worn_timber",
        new Rule("spruce_planks", "dark_oak_planks", .12),
        new Rule("spruce_fence", "air", .08),
        Rule.waterlogged("ladder", "north"));
    data.processors(
        "sooted_masonry",
        new Rule("deepslate_bricks", "cracked_deepslate_bricks", .15),
        new Rule("polished_blackstone_bricks", "cracked_polished_blackstone_bricks", .1),
        new Rule("stone_bricks", "cracked_stone_bricks", .15));
    data.processors(
        "sculk_creep",
        new Rule("deepslate_tiles", "sculk", .18),
        new Rule("deepslate_bricks", "cracked_deepslate_bricks", .1),
        new Rule("polished_deepslate", "sculk", .05),
        new Rule("stone_bricks", "cracked_stone_bricks", .1));
    data.processors(
        "scorched_blackstone",
        new Rule("polished_blackstone_bricks", "cracked_polished_blackstone_bricks", .18),
        new Rule("polished_blackstone", "blackstone", .1),
        new Rule("smooth_basalt", "blackstone", .1));
  }
}
