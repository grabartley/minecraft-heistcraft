package com.grahambartley.moredoors.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VanillaMaterialTexturesTest {

  private static final Path BLOCK_TEXTURES =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets/more-doors/textures/block");
  private static final String VANILLA_BLOCK = "minecraft:block/";

  private static final Set<String> KEPT_MOD_TEXTURES =
      Set.of(
          "automatic_door_sensor",
          "curtain_door_bottom_first",
          "curtain_door_bottom_inner",
          "curtain_door_bottom_last",
          "curtain_door_bottom_only",
          "curtain_door_middle_first",
          "curtain_door_middle_inner",
          "curtain_door_middle_last",
          "curtain_door_middle_only",
          "curtain_door_top_first",
          "curtain_door_top_inner",
          "curtain_door_top_last",
          "curtain_door_top_only",
          "door_hardware",
          "keyhole_switch_copper",
          "keyhole_switch_diamond",
          "keyhole_switch_gold",
          "keyhole_switch_iron",
          "keyhole_switch_netherite",
          "pet_door_flap",
          "screen_door_mesh",
          "shoji_door_paper",
          "stained_glass_door_lead");

  private static Stream<Arguments> doorMaterials() {
    return Stream.of(
        Arguments.of("amethyst_door", List.of("amethyst_block", "amethyst_cluster", "calcite")),
        Arguments.of("automatic_door", List.of("glass", "copper_block")),
        Arguments.of("barn_door", List.of("mangrove_planks", "birch_planks")),
        Arguments.of("barred_door", List.of("iron_block")),
        Arguments.of("bone_door", List.of("bone_block_side", "bone_block_top")),
        Arguments.of("deepslate_door", List.of("deepslate", "deepslate_tiles")),
        Arguments.of("drawbridge_door", List.of("spruce_planks", "dark_oak_planks")),
        Arguments.of("dutch_door", List.of("oak_planks", "spruce_planks")),
        Arguments.of("gilded_blackstone_door", List.of("polished_blackstone", "gold_block")),
        Arguments.of("glass_door", List.of("glass", "oak_planks")),
        Arguments.of("gold_door", List.of("gold_block", "raw_gold_block")),
        Arguments.of("ice_door", List.of("ice", "packed_ice")),
        Arguments.of("keep_door", List.of("dark_oak_planks")),
        Arguments.of("mushroom_door", List.of("red_mushroom_block", "mushroom_stem")),
        Arguments.of("netherite_door", List.of("netherite_block")),
        Arguments.of("pet_door", List.of("oak_planks", "spruce_planks")),
        Arguments.of("portcullis_door", List.of("dark_oak_planks", "anvil")),
        Arguments.of("porthole_door", List.of("spruce_planks", "glass", "copper_block")),
        Arguments.of("prismarine_door", List.of("prismarine_bricks", "sea_lantern")),
        Arguments.of("purpur_door", List.of("purpur_block", "end_rod")),
        Arguments.of("quartz_door", List.of("quartz_block_bottom")),
        Arguments.of("roller_shutter_door", List.of("iron_block")),
        Arguments.of("saloon_door", List.of("jungle_planks", "dark_oak_planks")),
        Arguments.of("sandstone_door", List.of("sandstone_top", "cut_sandstone")),
        Arguments.of("screen_door", List.of("birch_planks")),
        Arguments.of("sculk_door", List.of("black_concrete", "sculk")),
        Arguments.of("shoji_door", List.of("cherry_planks", "stripped_mangrove_log")),
        Arguments.of("tuff_brick_door", List.of("tuff_bricks", "copper_block")),
        Arguments.of("vault_door", List.of("iron_block")),
        Arguments.of("windowed_door", List.of("oak_planks", "glass", "stripped_oak_log")),
        Arguments.of("wrought_iron_door", List.of("anvil")));
  }

  private static Stream<Arguments> blockMaterials() {
    return Stream.of(
        Arguments.of("glass_hatch_inner_inner", "glass"),
        Arguments.of("iron_hatch_inner_inner", "iron_block"),
        Arguments.of("oak_hatch_inner_inner", "oak_planks"),
        Arguments.of("vault_hatch_inner_inner", "iron_block"),
        Arguments.of("locksmith_bench", "oak_planks"));
  }

  private static DoorStyleResources resourcesOf(final String style) {
    return ModDoors.DEFINITIONS.stream()
        .filter(definition -> definition.name().equals(style))
        .map(DoorStyleResources::forDefinition)
        .findFirst()
        .orElseThrow();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("doorMaterials")
  @DisplayName("a vanilla material door draws the vanilla texture, so a resource pack reaches it")
  void aVanillaMaterialDoorDrawsTheVanillaTexture(
      final String style, final List<String> materials) {
    final Set<String> drawn = resourcesOf(style).texturesDrawn();

    for (final String material : materials) {
      assertTrue(drawn.contains(VANILLA_BLOCK + material), style + " does not draw " + material);
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("doorMaterials")
  @DisplayName("a vanilla material door ships no panel texture of its own")
  void aVanillaMaterialDoorShipsNoPanelTexture(final String style, final List<String> materials) {
    for (final Path panel : resourcesOf(style).panelTextures()) {
      assertFalse(Files.exists(panel), style + " still ships " + panel);
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("blockMaterials")
  @DisplayName("a hatch and a block draw the vanilla material they are made of")
  void aHatchOrBlockDrawsItsVanillaMaterial(final String model, final String material) {
    final Set<String> drawn =
        DoorStyleResources.texturesDrawnBy(new DoorStyleResources(model, null).blockModel(model));

    assertTrue(drawn.contains(VANILLA_BLOCK + material), model + " does not draw " + material);
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"copper", "diamond", "gold", "iron", "netherite"})
  @DisplayName("a keyhole switch plate is the vanilla block of its metal")
  void aKeyholeSwitchPlateIsTheVanillaBlockOfItsMetal(final String metal) {
    final Path model =
        new DoorStyleResources("keyhole_switch", null).blockModel(metal + "_keyhole_switch");

    assertTrue(
        DoorStyleResources.texturesNamedBy(model).contains(VANILLA_BLOCK + metal + "_block"),
        metal + " switch should name the vanilla block");
  }

  @Test
  @DisplayName("a keyhole switch draws its plate from the metal slot")
  void aKeyholeSwitchDrawsItsPlateFromTheMetalSlot() throws IOException {
    final JsonObject model =
        new Gson()
            .fromJson(
                Files.readString(
                    new DoorStyleResources("keyhole_switch", null).blockModel("keyhole_switch")),
                JsonObject.class);
    final JsonObject top =
        model
            .getAsJsonArray("elements")
            .get(0)
            .getAsJsonObject()
            .getAsJsonObject("faces")
            .getAsJsonObject("up");

    assertEquals("#metal", top.get("texture").getAsString());
  }

  @Test
  @DisplayName("every block texture the mod ships is one with no vanilla equal")
  void everyShippedBlockTextureHasNoVanillaEqual() throws IOException {
    final Set<String> shipped = new TreeSet<>();
    try (Stream<Path> files = Files.list(BLOCK_TEXTURES)) {
      files.forEach(
          file -> shipped.add(file.getFileName().toString().replaceAll("\\.png(\\.mcmeta)?$", "")));
    }

    assertEquals(new TreeSet<>(KEPT_MOD_TEXTURES), shipped);
  }
}
