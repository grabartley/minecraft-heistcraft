package com.grahambartley.heistcraft.tools.structures.data;

import static com.grahambartley.heistcraft.tools.structures.data.Json.array;
import static com.grahambartley.heistcraft.tools.structures.data.Json.object;
import static com.grahambartley.heistcraft.tools.structures.data.WorldgenData.COVER;
import static com.grahambartley.heistcraft.tools.structures.data.WorldgenData.MC;
import static com.grahambartley.heistcraft.tools.structures.data.WorldgenData.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.data.WorldgenData.avoid;
import static com.grahambartley.heistcraft.tools.structures.data.WorldgenData.optional;
import static com.grahambartley.heistcraft.tools.structures.data.WorldgenData.towns;

import com.grahambartley.heistcraft.tools.structures.vaults.customs.CustomsHouse;
import java.util.List;

final class VaultPlacements {

  private static final String SURFACE = "surface_structures";
  private static final String UNDERGROUND = "underground_structures";
  private static final String HEIGHTMAP = "WORLD_SURFACE_WG";
  private static final int GENTLE_RISE = 6;

  private VaultPlacements() {}

  private static Object fence(final int level, final int emeralds) {
    return object("level", level, "emeralds", emeralds);
  }

  private static Object uniques(final int chance, final Object... finds) {
    return object("chance", chance, "finds", array(finds));
  }

  private static Object find(final String item, final String rarity) {
    return object("item", NAMESPACE + item, "rarity", rarity);
  }

  static void write(final WorldgenData data) {
    waystation(data);
    customsHouse(data);
    mint(data);
    bank(data);
    deepReserve(data);
    blackTreasury(data);
  }

  private static void waystation(final WorldgenData data) {
    data.vaultType(
        "waystation",
        object(
            "deposit_boxes",
            4,
            "skill_experience",
            200,
            "metals",
            array("gold"),
            "switches",
            "waystation",
            "uniques",
            uniques(
                20,
                find("toll_keepers_cap", "common"),
                find("road_wardens_cosh", "uncommon"),
                find("pocket_watch", "rare")),
            "survey",
            object("kit_emeralds", 8, "kit_sells_beside_fence", true)));
    for (final String g : List.of("plains", "taiga", "meadow")) {
      data.structure(
          "waystation_" + g,
          "waystation",
          "waystation_" + g,
          "vault/waystation/" + g + "/cabin",
          SURFACE,
          "beard_thin",
          4,
          96,
          0,
          HEIGHTMAP,
          object(
              "avoids",
              towns(),
              "siting",
              object(
                  "entrance",
                  object("piece", "/cabin_", "x", 13, "y", 1, "z", 8, "facing", "north"),
                  "max_rise",
                  GENTLE_RISE,
                  "cover",
                  COVER)));
    }
    data.spread(
        "waystation",
        "waystation",
        List.of("waystation_plains", "waystation_taiga", "waystation_meadow"),
        66,
        22,
        1740211);
    data.biomes(
        "waystation_plains", MC + "plains", MC + "sunflower_plains", optional("#c:is_plains"));
    data.biomes("waystation_taiga", "#" + MC + "is_taiga", optional("#c:is_taiga"));
    data.biomes("waystation_meadow", MC + "meadow");
  }

  private static void customsHouse(final WorldgenData data) {
    data.vaultType(
        "customs_house",
        object(
            "deposit_boxes",
            6,
            "skill_experience",
            300,
            "metals",
            array("copper"),
            "switches",
            "customs_house",
            "uniques",
            uniques(
                20,
                find("harbour_masters_coat", "common"),
                find("smugglers_case", "uncommon"),
                find("boarding_hook", "rare")),
            "survey",
            object("kit_emeralds", 12, "fence", fence(1, 12)),
            "failsafe",
            NAMESPACE + "tidewatch",
            "milestones",
            object("escape", "flood_escaped")));
    for (final String g : List.of("temperate", "cold")) {
      data.structure(
          "customs_house_" + g,
          "customs_house",
          "customs_house_" + g,
          "vault/customs_house/" + g + "/hall",
          SURFACE,
          "none",
          6,
          96,
          -14,
          HEIGHTMAP,
          object(
              "siting",
                  object(
                      "cover",
                      COVER,
                      "clear",
                      array(object("piece", "/hall_", "y", CustomsHouse.HALL_FLOOR))),
              "avoids", towns(),
              "footing", object("y", 44, "block", MC + "stone", "reach", 12),
              "openings", array(object("piece", "/pier_", "block", MC + "water", "y", 62))));
    }
    data.spread(
        "customs_house",
        "customs_house",
        List.of("customs_house_temperate", "customs_house_cold"),
        84,
        27,
        1740212);
    data.biomes("customs_house_temperate", MC + "beach", optional("#c:is_beach"));
    data.biomes(
        "customs_house_cold",
        MC + "snowy_beach",
        MC + "stony_shore",
        optional("#c:is_stony_shores"));
  }

  private static void mint(final WorldgenData data) {
    data.vaultType(
        "mint",
        object(
            "deposit_boxes",
            7,
            "skill_experience",
            400,
            "metals",
            array("iron"),
            "switches",
            "mint",
            "uniques",
            uniques(
                20,
                find("engravers_loupe", "common"),
                find("recut_die", "uncommon"),
                find("gilding_kit", "rare")),
            "survey",
            object("kit_emeralds", 16, "fence", fence(1, 14)),
            "failsafe",
            NAMESPACE + "pour",
            "milestones",
            object("escape", "pour_escaped"),
            "furnaces_mask_footsteps",
            true));
    data.structure(
        "mint",
        "mint",
        "mint",
        "vault/mint/head",
        UNDERGROUND,
        "none",
        9,
        112,
        0,
        HEIGHTMAP,
        object(
            "avoids", towns(),
            "openings", array(object("piece", "/mouth_", "block", MC + "air", "rise", 3)),
            "siting",
                object(
                    "doors",
                    array(
                        object(
                            "piece", "/mouth_", "x", 0, "y", 1, "z", 3, "facing", "west", "surface",
                            true),
                        object(
                            "piece", "/head_", "x", 5, "y", 0, "z", 1, "facing", "north", "surface",
                            true)))));
    data.spread("mint", "mint", List.of("mint"), 96, 30, 1740213);
    data.biomes(
        "mint",
        MC + "stony_peaks",
        MC + "jagged_peaks",
        MC + "frozen_peaks",
        MC + "snowy_slopes",
        MC + "grove",
        MC + "windswept_hills",
        MC + "windswept_gravelly_hills",
        optional("#c:is_mountain/peak"),
        optional("#c:is_mountain/slope"));
  }

  private static void bank(final WorldgenData data) {
    data.vaultType(
        "bank",
        object(
            "deposit_boxes",
            17,
            "skill_experience",
            600,
            "metals",
            array("gold", "iron", "diamond"),
            "switches",
            "bank",
            "uniques",
            uniques(
                25,
                find("bankers_waistcoat", "common"),
                find("diamond_drill_bit", "uncommon"),
                find("cashiers_pistol", "rare")),
            "survey",
            object("kit_emeralds", 24, "fence", fence(2, 30)),
            "seals",
            object("unless", "deep_reserve"),
            "failsafe",
            NAMESPACE + "cistern",
            "milestones",
            object("every_metal", "bank_levels_looted")));
    for (final String g : List.of("plains", "desert", "savanna")) {
      data.structure(
          "bank_" + g,
          "bank",
          "bank_" + g,
          "vault/bank/" + g + "/hall",
          SURFACE,
          "beard_thin",
          7,
          110,
          0,
          HEIGHTMAP,
          object(
              "wards",
              3,
              "avoids",
              towns(),
              "siting",
              object(
                  "entrance",
                  object("piece", "/hall_", "x", 17, "y", 0, "z", 30, "facing", "south"),
                  "max_rise",
                  GENTLE_RISE,
                  "cover",
                  COVER)));
    }
    data.spread(
        "bank", "bank", List.of("bank_plains", "bank_desert", "bank_savanna"), 120, 36, 1740214);
    data.biomes("bank_plains", MC + "plains", MC + "sunflower_plains", optional("#c:is_plains"));
    data.biomes("bank_desert", MC + "desert", optional("#c:is_desert"));
    data.biomes("bank_savanna", "#" + MC + "is_savanna", optional("#c:is_savanna"));
  }

  private static void deepReserve(final WorldgenData data) {
    data.vaultType(
        "deep_reserve",
        object(
            "deposit_boxes",
            6,
            "skill_experience",
            700,
            "box_rolls",
            object("min", 8, "max", 11),
            "metals",
            array("diamond"),
            "switches",
            "deep_reserve",
            "uniques",
            uniques(
                30,
                find("reserve_mask", "common"),
                find("padded_haul_bag", "uncommon"),
                find("drill_muffler", "rare")),
            "survey",
            object("kit_emeralds", 28, "fence", fence(3, 44)),
            "seals",
            object(),
            "failsafe",
            NAMESPACE + "moat",
            "milestones",
            object("quiet_top_prize", "reserve_robbed_quiet")));
    data.structure(
        "deep_reserve",
        "deep_reserve",
        "deep_reserve",
        "vault/deep_reserve/head",
        UNDERGROUND,
        "none",
        7,
        116,
        0,
        HEIGHTMAP,
        object(
            "avoids",
            towns(),
            "biome_offset",
            -100,
            "dimension_padding",
            4,
            "siting",
            object(
                "entrance",
                object("piece", "/head_", "x", 7, "y", 0, "z", 12, "facing", "south"),
                "max_rise",
                GENTLE_RISE)));
    data.spread("deep_reserve", "deep_reserve", List.of("deep_reserve"), 120, 36, 1740215);
    data.biomes(
        "deep_reserve",
        MC + "deep_dark",
        MC + "dripstone_caves",
        MC + "lush_caves",
        MC + "plains",
        MC + "sunflower_plains",
        MC + "snowy_plains",
        MC + "desert",
        MC + "swamp",
        "#" + MC + "is_forest",
        "#" + MC + "is_taiga",
        "#" + MC + "is_savanna",
        "#" + MC + "is_badlands",
        optional("#c:is_plains"),
        optional("#c:is_forest"),
        optional("#c:is_taiga"),
        optional("#c:is_savanna"),
        optional("#c:is_desert"),
        optional("#c:is_swamp"));
  }

  private static void blackTreasury(final WorldgenData data) {
    data.vaultType(
        "black_treasury",
        object(
            "deposit_boxes",
            6,
            "skill_experience",
            900,
            "metals",
            array("netherite"),
            "switches",
            "black_treasury",
            "uniques",
            uniques(
                50,
                object(
                    "item",
                    NAMESPACE + "skeleton_key",
                    "rarity",
                    "common",
                    "setting",
                    "skeleton_key"),
                find("whisper_pick", "uncommon"),
                find("vault_crown", "rare")),
            "survey",
            object("kit_emeralds", 32, "fence", fence(5, 60)),
            "failsafe",
            NAMESPACE + "chains"));
    data.structure(
        "black_treasury",
        "black_treasury",
        "black_treasury",
        "vault/black_treasury/gatehouse",
        "top_layer_modification",
        "none",
        7,
        100,
        40,
        null,
        object(
            "avoids", array(avoid("nether_complexes", 8)),
            "shuns",
                object("biomes", array(MC + "crimson_forest", MC + "warped_forest"), "reach", 96),
            "footing",
                object(
                    "y",
                    31,
                    "block",
                    MC + "lava",
                    "reach",
                    24,
                    "body",
                    object(
                        "shore",
                        array("/landing_"),
                        "basin",
                        object(
                            "margin", 3, "spread", 6, "depth", 4, "headroom", 8, "shore_gap", 3))),
            "siting",
                object(
                    "doors",
                    array(
                        object("piece", "/landing_", "x", 11, "y", 5, "z", 5, "facing", "east")))));
    data.spread("black_treasury", "black_treasury", List.of("black_treasury"), 108, 36, 1740216);
    data.biomes("black_treasury", "#" + MC + "is_nether", optional("#c:is_nether"));
  }
}
