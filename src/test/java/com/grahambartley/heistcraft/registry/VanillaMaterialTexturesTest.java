package com.grahambartley.heistcraft.registry;

import static com.grahambartley.heistcraft.registry.ModelFiles.elementsOf;
import static com.grahambartley.heistcraft.registry.ModelFiles.modelAt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.dye.DoorDye;
import com.grahambartley.heistcraft.hatch.ModHatches;
import com.grahambartley.heistcraft.leaf.LeafGrid;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VanillaMaterialTexturesTest {

  private static final Path TEXTURES =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets/heistcraft/textures");
  private static final Path BLOCK_TEXTURES = TEXTURES.resolve("block");
  private static final Path ITEM_TEXTURES = TEXTURES.resolve("item");
  private static final Path ITEM_MODELS =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets/heistcraft/models/item");
  private static final Path GUN_MOD_MODELS =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets/heistcraft/gun_mod_models");
  private static final String FITTED_PART = "fitted/";
  private static final String ITEM_TILE = "heistcraft:item/arms/";
  private static final String MOD_TEXTURE = "heistcraft:";
  private static final Path BLOCK_MODELS =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets/heistcraft/models/block");
  private static final String VANILLA_BLOCK = "minecraft:block/";
  private static final Set<String> FLAT_BY_DESIGN =
      Set.of(
          "blueprint",
          "deed",
          "seal",
          "fence_signet",
          "survey_map",
          "doorbell",
          "counting_order_uniform",
          "heist_mask",
          "soft_boots",
          "toll_keepers_cap",
          "harbour_masters_coat",
          "bankers_waistcoat",
          "reserve_mask");
  private static final String DYED_GLASS_SLOT = "#glass";
  private static final int WINDOW_LOW = 4;
  private static final int WINDOW_HIGH = 12;
  private static final int QUAD = 8;
  private static final int CUBE_LIMIT = 30;

  private static final Set<List<Double>> GLINTS =
      Set.of(List.of(2.0, 2.0, 5.0, 5.0), List.of(12.0, 12.0, 14.0, 14.0));

  private static final Set<String> BORDERED = borderedTextures();

  private static final Set<String> KEPT_MOD_TEXTURES =
      Set.of(
          "automatic_door_sensor",
          "counting_order_crest",
          "counting_order_lacquer",
          "heist_papers",
          "leather",
          "ledger_eye_iris",
          "reinforced_overlay",
          "safe_dial",
          "vault_bell_pull",
          "vault_lamp_alarm",
          "vault_lamp_dark",
          "vault_lamp_failsafe",
          "vault_lamp_quiet",
          "vault_lamp_stirring",
          "curtain_door_cloth",
          "door_hardware",
          "keyhole_switch_copper",
          "keyhole_switch_diamond",
          "keyhole_switch_gold",
          "keyhole_switch_iron",
          "keyhole_switch_netherite",
          "pet_door_flap",
          "prize_light_unique",
          "prize_ring_ordinary",
          "prize_ring_unique",
          "screen_door_mesh",
          "shoji_door_paper",
          "stained_glass_door_lead",
          "twin_keyhole");

  private static Set<String> borderedTextures() {
    final Set<String> textures = new TreeSet<>();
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
      textures.add(VANILLA_BLOCK + name);
    }
    for (final DoorDye dye : DoorDye.values()) {
      textures.add(VANILLA_BLOCK + dye.asString() + "_stained_glass");
    }
    return textures;
  }

  private static Stream<Arguments> doorMaterials() {
    return Stream.of(
        Arguments.of("amethyst_door", List.of("amethyst_block", "amethyst_cluster", "calcite")),
        Arguments.of("automatic_door", List.of("glass", "copper_block")),
        Arguments.of("barn_door", List.of("mangrove_planks", "birch_planks")),
        Arguments.of("barred_door", List.of("iron_block")),
        Arguments.of("bone_door", List.of("bone_block_side", "polished_deepslate")),
        Arguments.of("deepslate_door", List.of("deepslate", "polished_deepslate")),
        Arguments.of("drawbridge_door", List.of("spruce_planks", "dark_oak_planks")),
        Arguments.of("dutch_door", List.of("oak_planks", "dark_oak_planks", "stripped_oak_log")),
        Arguments.of("gilded_blackstone_door", List.of("polished_blackstone", "gold_block")),
        Arguments.of("glass_door", List.of("glass", "oak_planks")),
        Arguments.of("gold_door", List.of("gold_block")),
        Arguments.of("ice_door", List.of("ice", "packed_ice")),
        Arguments.of("keep_door", List.of("dark_oak_planks")),
        Arguments.of("mushroom_door", List.of("red_mushroom_block", "mushroom_stem")),
        Arguments.of("netherite_door", List.of("netherite_block")),
        Arguments.of("pet_door", List.of("jungle_planks", "stripped_jungle_log")),
        Arguments.of("portcullis_door", List.of("dark_oak_planks", "anvil")),
        Arguments.of("porthole_door", List.of("spruce_planks", "glass")),
        Arguments.of("prismarine_door", List.of("prismarine", "sea_lantern")),
        Arguments.of("purpur_door", List.of("purpur_block", "end_rod")),
        Arguments.of("quartz_door", List.of("quartz_block_bottom")),
        Arguments.of("roller_shutter_door", List.of("iron_block")),
        Arguments.of("saloon_door", List.of("jungle_planks", "dark_oak_planks")),
        Arguments.of("sandstone_door", List.of("sandstone_top", "cut_sandstone")),
        Arguments.of("screen_door", List.of("birch_planks")),
        Arguments.of("sculk_door", List.of("sculk")),
        Arguments.of("shoji_door", List.of("spruce_planks", "stripped_dark_oak_log")),
        Arguments.of("tuff_brick_door", List.of("tuff_bricks", "copper_block")),
        Arguments.of("vault_door", List.of("iron_block")),
        Arguments.of("windowed_door", List.of("oak_planks", "glass", "spruce_planks")),
        Arguments.of("wrought_iron_door", List.of("anvil")));
  }

  private static Stream<Arguments> blockMaterials() {
    return Stream.of(
        Arguments.of("glass_hatch", "glass"),
        Arguments.of("iron_hatch", "iron_block"),
        Arguments.of("oak_hatch", "oak_planks"),
        Arguments.of("vault_hatch_inner_inner", "iron_block"),
        Arguments.of("locksmith_bench", "oak_planks"),
        Arguments.of("combination_safe", "anvil"),
        Arguments.of("contract_board", "stripped_dark_oak_log"),
        Arguments.of("gun_rack", "dark_oak_planks"),
        Arguments.of("gunsmith_bench", "dark_oak_planks"),
        Arguments.of("plan_board", "packed_mud"),
        Arguments.of("planning_table", "dark_oak_planks"),
        Arguments.of("relic_case_top", "gold_block"),
        Arguments.of("safe_house_bed_head", "white_wool"));
  }

  private static Stream<Arguments> quadPanels() {
    return Stream.of(
        Arguments.of("vault_door_middle_inner_left"), Arguments.of("vault_hatch_inner_inner"));
  }

  private static boolean isGlint(final JsonObject face) {
    final double[] uv = uvOf(face);
    return GLINTS.contains(
        List.of(
            Math.min(uv[0], uv[2]),
            Math.min(uv[1], uv[3]),
            Math.max(uv[0], uv[2]),
            Math.max(uv[1], uv[3])));
  }

  private static long glintsIn(final JsonObject model) {
    return elementsOf(model)
        .flatMap(
            element -> element.getAsJsonObject().getAsJsonObject("faces").asMap().values().stream())
        .map(JsonElement::getAsJsonObject)
        .filter(face -> model.has("textures") && drawsABorderedTexture(model, face))
        .filter(VanillaMaterialTexturesTest::isGlint)
        .count();
  }

  private static Stream<Path> cellModels() throws IOException {
    final List<String> styles = new ArrayList<>();
    ModDoors.DEFINITIONS.forEach(definition -> styles.add(definition.name() + "_"));
    ModHatches.DEFINITIONS.forEach(definition -> styles.add(definition.name() + "_"));
    try (Stream<Path> files = Files.list(BLOCK_MODELS)) {
      return files
          .filter(file -> file.toString().endsWith(".json"))
          .filter(file -> styles.stream().anyMatch(file.getFileName().toString()::startsWith))
          .toList()
          .stream();
    }
  }

  private static Stream<Path> drawnModels() throws IOException {
    final List<Path> models = new ArrayList<>(cellModels().toList());
    ModDoors.DEFINITIONS.forEach(
        definition -> models.addAll(DoorStyleResources.forDefinition(definition).leafPieces()));
    ModHatches.DEFINITIONS.forEach(
        definition -> models.addAll(new DoorStyleResources(definition.name(), null).leafPieces()));
    models.addAll(HeistPropAssetsTest.models().toList());
    return models.stream();
  }

  private static boolean drawsABorderedTexture(final JsonObject model, final JsonObject face) {
    final String reference = face.get("texture").getAsString();
    if (DYED_GLASS_SLOT.equals(reference)) {
      return true;
    }
    final JsonElement texture = model.getAsJsonObject("textures").get(reference.substring(1));
    return texture != null && BORDERED.contains(texture.getAsString());
  }

  private static boolean drawsGlass(final JsonObject model, final JsonObject face) {
    final String reference = face.get("texture").getAsString();
    if (DYED_GLASS_SLOT.equals(reference)) {
      return true;
    }
    final JsonElement texture = model.getAsJsonObject("textures").get(reference.substring(1));
    return texture != null && texture.getAsString().matches("minecraft:block/([a-z_]+_)?glass");
  }

  private static double[] uvOf(final JsonObject face) {
    final JsonArray uv = face.getAsJsonArray("uv");
    return new double[] {
      uv.get(0).getAsDouble(),
      uv.get(1).getAsDouble(),
      uv.get(2).getAsDouble(),
      uv.get(3).getAsDouble()
    };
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
    final DoorStyleResources resources = new DoorStyleResources(model, null);
    final Set<String> drawn =
        new TreeSet<>(DoorStyleResources.texturesDrawnBy(resources.blockModel(model)));
    resources
        .leafPieces()
        .forEach(piece -> drawn.addAll(DoorStyleResources.texturesDrawnBy(piece)));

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
  @DisplayName("a bordered vanilla texture is only ever drawn from inside its border")
  void aBorderedTextureIsDrawnFromInsideItsBorder() throws IOException {
    final List<Path> models = drawnModels().toList();

    assertFalse(models.isEmpty());
    for (final Path file : models) {
      final JsonObject model = modelAt(file);
      elementsOf(model)
          .flatMap(
              element ->
                  element.getAsJsonObject().getAsJsonObject("faces").asMap().values().stream())
          .map(JsonElement::getAsJsonObject)
          .filter(face -> model.has("textures") && drawsABorderedTexture(model, face))
          .filter(face -> !isGlint(face))
          .forEach(
              face -> {
                for (final double value : uvOf(face)) {
                  assertTrue(
                      value >= WINDOW_LOW && value <= WINDOW_HIGH,
                      file.getFileName() + " reads the border at " + face);
                }
              });
    }
  }

  @Test
  @DisplayName("a glint never sits in a cell that repeats on a big door")
  void aGlintNeverSitsInACellThatRepeats() throws IOException {
    for (final Path file : cellModels().toList()) {
      final String name = file.getFileName().toString();
      if (name.contains("_middle_") || name.contains("_inner")) {
        assertEquals(0, glintsIn(modelAt(file)), name + " repeats its glint");
      }
    }
  }

  @Test
  @DisplayName("every style with clear glass is checked for a glint")
  void everyGlassStyleIsChecked() throws IOException {
    final List<String> styles = clearPaneStyles().toList();

    assertTrue(
        styles.containsAll(List.of("glass_door", "glass_hatch", "porthole_door")),
        styles::toString);
  }

  private static Stream<String> clearPaneStyles() throws IOException {
    final List<String> styles = new ArrayList<>();
    for (final String style : DoorStyleResources.leafStyles()) {
      if (drawsClearGlass(style)) {
        styles.add(style);
      }
    }
    return styles.stream();
  }

  private static boolean drawsClearGlass(final String style) throws IOException {
    for (final JsonElement size : leafIndexOf(style).getAsJsonObject("sizes").asMap().values()) {
      for (final JsonElement piece : size.getAsJsonObject().getAsJsonArray("left")) {
        final JsonObject model = modelAt(leafPiece(style, piece.getAsString()));
        final boolean glass =
            elementsOf(model)
                .flatMap(
                    element ->
                        element
                            .getAsJsonObject()
                            .getAsJsonObject("faces")
                            .asMap()
                            .values()
                            .stream())
                .map(JsonElement::getAsJsonObject)
                .anyMatch(face -> model.has("textures") && drawsGlass(model, face));
        if (glass) {
          return true;
        }
      }
    }
    return false;
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("clearPaneStyles")
  @DisplayName("a clear pane shows a glint from the vanilla glass at every size")
  void aClearPaneShowsAGlintAtEverySize(final String style) throws IOException {
    final JsonObject sizes = leafIndexOf(style).getAsJsonObject("sizes");

    assertFalse(sizes.isEmpty());
    for (final Map.Entry<String, JsonElement> size : sizes.entrySet()) {
      long glints = 0;
      for (final JsonElement piece : size.getValue().getAsJsonObject().getAsJsonArray("left")) {
        glints += glintsIn(modelAt(leafPiece(style, piece.getAsString())));
      }
      assertTrue(glints > 0, style + " shows no glint at " + size.getKey());
    }
  }

  @Test
  @DisplayName("a glint never sits in a piece that a big door grows or repeats")
  void aGlintNeverSitsInAPieceThatGrows() throws IOException {
    int grown = 0;
    for (final String style : DoorStyleResources.leafStyles()) {
      for (final JsonElement size : leafIndexOf(style).getAsJsonObject("sizes").asMap().values()) {
        final JsonObject grow = size.getAsJsonObject().getAsJsonObject("grow");
        if (grow == null) {
          continue;
        }
        for (final String hinge : List.of("left", "right")) {
          if (!grow.has(hinge)) {
            continue;
          }
          for (final JsonElement piece : grow.getAsJsonObject(hinge).asMap().values()) {
            grown++;
            assertEquals(
                0,
                glintsIn(modelAt(leafPiece(style, piece.getAsString()))),
                style + " grows a glint in " + piece.getAsString());
          }
        }
      }
    }
    assertTrue(grown > 0);
  }

  private static JsonObject leafIndexOf(final String style) {
    return new DoorStyleResources(style, null).readLeafIndex();
  }

  private static Path leafPiece(final String style, final String piece) {
    return DoorStyleResources.model(
        Identifier.of(HeistCraft.MOD_ID, "block/leaf/" + style + "/" + piece));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("quadPanels")
  @DisplayName("neighbouring quads of a bordered panel are turned opposite ways")
  void neighbouringQuadsAreTurnedOppositeWays(final String name) throws IOException {
    final JsonObject model = modelAt(BLOCK_MODELS.resolve(name + ".json"));
    final Map<String, Boolean> turnedAt = new HashMap<>();
    elementsOf(model)
        .map(JsonElement::getAsJsonObject)
        .forEach(element -> recordFullQuads(model, element, turnedAt));

    assertEquals(4, turnedAt.size(), name + " should cover its cell with four quads");
    assertEquals(turnedAt.get("0:0"), turnedAt.get("8:8"), name);
    assertEquals(turnedAt.get("8:0"), turnedAt.get("0:8"), name);
    assertFalse(turnedAt.get("0:0").equals(turnedAt.get("8:0")), name);
  }

  private static void recordFullQuads(
      final JsonObject model, final JsonObject element, final Map<String, Boolean> turnedAt) {
    final JsonArray from = element.getAsJsonArray("from");
    final JsonArray to = element.getAsJsonArray("to");
    final List<Integer> corner = new ArrayList<>();
    for (int axis = 0; axis < from.size(); axis++) {
      if (to.get(axis).getAsDouble() - from.get(axis).getAsDouble() == QUAD) {
        corner.add(from.get(axis).getAsInt());
      }
    }
    if (corner.size() != 2) {
      return;
    }
    final JsonObject faces = element.getAsJsonObject("faces");
    List.of("west", "north", "up").stream()
        .filter(faces::has)
        .map(faces::getAsJsonObject)
        .filter(face -> drawsABorderedTexture(model, face))
        .findFirst()
        .ifPresent(
            face ->
                turnedAt.put(corner.get(0) + ":" + corner.get(1), uvOf(face)[0] > uvOf(face)[2]));
  }

  static Stream<String> leafStyles() {
    return DoorStyleResources.leafStyles().stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("leafStyles")
  @DisplayName("nothing solid sits inside a pane, so every pane is clear through the leaf")
  void nothingSolidSitsInsideAPane(final String style) throws IOException {
    for (final Path piece : new DoorStyleResources(style, null).leafPieces()) {
      assertEquals(0, solidsInsidePanes(modelAt(piece)), piece.toString());
    }
  }

  @Test
  @DisplayName("a stud inside a pane is caught, and a frame round its edge is not")
  void aStudInsideAPaneIsCaught() {
    final String frame =
        "{\"from\":[0,0,6],\"to\":[16,2,10],\"faces\":{\"north\":{\"texture\":\"#t1\"}}}";
    final String pane =
        "{\"from\":[1,1,7.5],\"to\":[15,15,8.5],\"faces\":{\"north\":{\"texture\":\"#t0\"}}}";
    final String stud =
        "{\"from\":[7,7,6],\"to\":[9,9,10],\"faces\":{\"north\":{\"texture\":\"#t1\"}}}";
    final String textures =
        "\"textures\":{\"t0\":\"minecraft:block/glass\",\"t1\":\"minecraft:block/iron_block\"}";
    assertEquals(
        0,
        solidsInsidePanes(
            new Gson()
                .fromJson(
                    "{" + textures + ",\"elements\":[" + frame + "," + pane + "]}",
                    JsonObject.class)));
    assertEquals(
        1,
        solidsInsidePanes(
            new Gson()
                .fromJson(
                    "{" + textures + ",\"elements\":[" + frame + "," + pane + "," + stud + "]}",
                    JsonObject.class)));
  }

  private static long solidsInsidePanes(final JsonObject model) {
    final List<JsonObject> panes = new ArrayList<>();
    final List<JsonObject> solids = new ArrayList<>();
    elementsOf(model)
        .map(JsonElement::getAsJsonObject)
        .forEach(element -> (isGlass(model, element) ? panes : solids).add(element));
    long inside = 0;
    for (final JsonObject pane : panes) {
      final int[] across = broadAxes(pane);
      for (final JsonObject solid : solids) {
        if (within(solid, pane, across[0]) && within(solid, pane, across[1])) {
          inside++;
        }
      }
    }
    return inside;
  }

  private static boolean isGlass(final JsonObject model, final JsonObject element) {
    return element.getAsJsonObject("faces").asMap().values().stream()
        .anyMatch(face -> drawsGlass(model, face.getAsJsonObject()));
  }

  private static int[] broadAxes(final JsonObject element) {
    int thinnest = 0;
    for (int axis = 1; axis < 3; axis++) {
      if (size(element, axis) < size(element, thinnest)) {
        thinnest = axis;
      }
    }
    return thinnest == 0 ? new int[] {1, 2} : thinnest == 1 ? new int[] {0, 2} : new int[] {0, 1};
  }

  private static double size(final JsonObject element, final int axis) {
    return element.getAsJsonArray("to").get(axis).getAsDouble()
        - element.getAsJsonArray("from").get(axis).getAsDouble();
  }

  private static boolean within(final JsonObject solid, final JsonObject pane, final int axis) {
    return solid.getAsJsonArray("from").get(axis).getAsDouble()
            > pane.getAsJsonArray("from").get(axis).getAsDouble()
        && solid.getAsJsonArray("to").get(axis).getAsDouble()
            < pane.getAsJsonArray("to").get(axis).getAsDouble();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("leafStyles")
  @DisplayName("every composed leaf stays inside the cube limit per cell up to nine by nine")
  void everyComposedLeafStaysInsideTheCubeLimitUpToNineByNine(final String style)
      throws IOException {
    final LeafGrid grid = LeafGrid.parse(style, leafIndexOf(style));
    final Map<String, Long> cubes = new HashMap<>();
    for (final String hinge : List.of(LeafGrid.LEFT, LeafGrid.RIGHT)) {
      for (int width = 1; width <= 9; width++) {
        for (int height = 1; height <= 9; height++) {
          long total = 0;
          for (int column = 0; column < width; column++) {
            final Optional<String> flap = grid.flap(width, height, column, hinge);
            for (int row = 0; row < height; row++) {
              final long cell =
                  grid.piece(width, height, column, row, hinge)
                      .map(piece -> cubes(style, piece, cubes))
                      .orElse(0L);
              total +=
                  row == 0
                      ? Math.max(cell, flap.map(piece -> cubes(style, piece, cubes)).orElse(0L))
                      : cell;
            }
          }
          assertTrue(
              total <= (long) CUBE_LIMIT * width * height,
              style + " draws " + total + " cubes at " + width + "x" + height + " " + hinge);
        }
      }
    }
  }

  private static long cubes(final String style, final String piece, final Map<String, Long> seen) {
    return seen.computeIfAbsent(
        piece,
        name -> {
          try {
            return elementsOf(modelAt(leafPiece(style, name))).count();
          } catch (final IOException e) {
            throw new UncheckedIOException(e);
          }
        });
  }

  @Test
  @DisplayName(
      "every door or hatch block model, such as a kept cell or a hatch rail, stays inside the cube limit")
  void everyDoorBlockModelStaysInsideTheCubeLimit() throws IOException {
    for (final Path file : cellModels().toList()) {
      assertTrue(
          elementsOf(modelAt(file)).count() <= CUBE_LIMIT,
          file.getFileName() + " has too many cubes");
    }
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

  private static Stream<String> itemModels() throws IOException {
    try (Stream<Path> files = Files.walk(ITEM_MODELS)) {
      return files
          .filter(Files::isRegularFile)
          .map(file -> ITEM_MODELS.relativize(file).toString().replace(".json", ""))
          .sorted()
          .toList()
          .stream();
    }
  }

  private static Stream<String> solidItems() throws IOException {
    return solidModels().filter(model -> !model.startsWith(FITTED_PART));
  }

  private static Stream<String> solidModels() throws IOException {
    final List<String> solid = new ArrayList<>();
    for (final String item : itemModels().toList()) {
      if (modelAt(ITEM_MODELS.resolve(item + ".json")).has("elements")) {
        solid.add(item);
      }
    }
    return solid.stream();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("itemModels")
  @DisplayName(
      "an item is a flat sprite only when it is a door, a paper, a doorbell or something worn")
  void anItemIsFlatOnlyByDesign(final String item) throws IOException {
    final String parent =
        Optional.ofNullable(modelAt(ITEM_MODELS.resolve(item + ".json")).get("parent"))
            .map(JsonElement::getAsString)
            .orElse("");
    final boolean flat = parent.endsWith("item/generated") || parent.endsWith("item/handheld");

    assertEquals(item.endsWith("_door") || FLAT_BY_DESIGN.contains(item), flat, item);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("solidItems")
  @DisplayName("a solid item model is more than one cube")
  void aSolidItemIsNotFlat(final String item) throws IOException {
    assertTrue(elementsOf(modelAt(ITEM_MODELS.resolve(item + ".json"))).count() > 1, item);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("solidModels")
  @DisplayName("a solid item model draws only textures that ship, and no leftover sprite")
  void aSolidModelDrawsOnlyShippedTextures(final String item) throws IOException {
    final JsonObject model = modelAt(ITEM_MODELS.resolve(item + ".json"));
    final Set<String> drawn = new TreeSet<>();
    for (final Map.Entry<String, JsonElement> texture :
        model.getAsJsonObject("textures").entrySet()) {
      final String id = texture.getValue().getAsString();
      drawn.add(id);
      if (id.startsWith("minecraft:")) {
        continue;
      }
      assertTrue(id.startsWith(MOD_TEXTURE), item + " draws " + id);
      assertTrue(
          Files.exists(TEXTURES.resolve(id.substring(MOD_TEXTURE.length()) + ".png")),
          item + " draws a missing texture " + id);
    }
    assertFalse(
        Files.exists(ITEM_TEXTURES.resolve(item + ".png"))
            && !drawn.contains(MOD_TEXTURE + "item/" + item),
        item + " ships a sprite its model never draws");
  }

  @Test
  @DisplayName("every arms tile the mod ships is drawn by an item model or a weapon finish")
  void everyArmsTileIsDrawn() throws IOException {
    final Set<String> drawn = new TreeSet<>();
    for (final Path folder : List.of(ITEM_MODELS, GUN_MOD_MODELS)) {
      try (Stream<Path> files = Files.walk(folder)) {
        for (final Path file : files.filter(Files::isRegularFile).toList()) {
          final JsonObject textures = modelAt(file).getAsJsonObject("textures");
          if (textures == null) {
            continue;
          }
          for (final Map.Entry<String, JsonElement> texture : textures.entrySet()) {
            final String id = texture.getValue().getAsString();
            if (id.startsWith(ITEM_TILE)) {
              drawn.add(id.substring(ITEM_TILE.length()));
            }
          }
        }
      }
    }
    final Set<String> shipped = new TreeSet<>();
    try (Stream<Path> files = Files.list(ITEM_TEXTURES.resolve("arms"))) {
      files.forEach(file -> shipped.add(file.getFileName().toString().replace(".png", "")));
    }

    assertEquals(shipped, drawn);
  }
}
