package com.grahambartley.heistcraft.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.HeistCraft;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class HeistPropModelsTest {

  private static final Path ASSETS =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets").resolve(HeistCraft.MOD_ID);
  private static final Path MODELS = ASSETS.resolve("models");
  private static final Path SOURCES = Path.of("tools/models/props");
  private static final double LOWEST = -16;
  private static final double HIGHEST = 32;
  private static final double TILE = 16;

  private static final List<String> BLOCKS =
      List.of(
          "combination_safe",
          "combination_safe_dial",
          "combination_safe_door",
          "combination_safe_handle",
          "contract_board",
          "gun_rack",
          "gunsmith_bench",
          "ledger_eye",
          "ledger_eye_head",
          "ledger_eye_head_off",
          "plan_board",
          "plan_board_planned",
          "planning_table",
          "relic_case_bottom",
          "relic_case_top",
          "relic_case_top_open",
          "safe_house_bed_foot",
          "safe_house_bed_head");
  private static final List<String> ENTITIES =
      List.of(
          "bullion_cart",
          "guard_cart",
          "horse_bridle",
          "horse_bridle_plume",
          "horse_harness",
          "rail_cart_wheelset",
          "tax_wagon",
          "tax_wagon_pole",
          "tax_wagon_wheel_back",
          "tax_wagon_wheel_front");
  private static final List<String> COMPOSED_ITEMS =
      List.of("combination_safe", "ledger_eye", "relic_case", "safe_house_bed");
  private static final List<String> ITEMS_OF_ONE_BLOCK =
      List.of("contract_board", "gun_rack", "gunsmith_bench", "plan_board", "planning_table");

  static Stream<Path> models() {
    return Stream.of(under("block", BLOCKS), under("entity", ENTITIES), composedItems())
        .flatMap(files -> files);
  }

  private static Stream<Path> composedItems() {
    return under("item", COMPOSED_ITEMS);
  }

  private static Stream<Path> under(final String folder, final List<String> names) {
    return names.stream().map(name -> MODELS.resolve(folder).resolve(name + ".json"));
  }

  static Stream<String> itemsOfOneBlock() {
    return ITEMS_OF_ONE_BLOCK.stream();
  }

  static Stream<String> sources() {
    return Stream.of(
            BLOCKS.stream(), ENTITIES.stream(), COMPOSED_ITEMS.stream().map(name -> name + "_item"))
        .flatMap(names -> names);
  }

  private static JsonObject read(final Path file) throws IOException {
    return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
  }

  private static List<JsonObject> elementsOf(final JsonObject model) {
    return model.getAsJsonArray("elements").asList().stream()
        .map(JsonElement::getAsJsonObject)
        .toList();
  }

  private static Collection<JsonElement> facesOf(final JsonObject element) {
    return element.getAsJsonObject("faces").asMap().values();
  }

  private static void assertWithin(
      final double low, final double high, final JsonArray values, final String what) {
    for (final JsonElement value : values) {
      assertTrue(value.getAsDouble() >= low && value.getAsDouble() <= high, what + " " + values);
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("models")
  @DisplayName("every cube of a prop fits the space the game allows a model")
  void everyCubeFitsTheSpaceTheGameAllows(final Path file) throws IOException {
    final List<JsonObject> elements = elementsOf(read(file));

    assertFalse(elements.isEmpty());
    for (final JsonObject element : elements) {
      assertWithin(LOWEST, HIGHEST, element.getAsJsonArray("from"), "from");
      assertWithin(LOWEST, HIGHEST, element.getAsJsonArray("to"), "to");
      for (final JsonElement face : facesOf(element)) {
        assertWithin(0, TILE, face.getAsJsonObject().getAsJsonArray("uv"), "uv");
      }
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("models")
  @DisplayName("every face of a prop names a texture slot the model fills")
  void everyFaceNamesAFilledSlot(final Path file) throws IOException {
    final JsonObject model = read(file);
    final JsonObject textures = model.getAsJsonObject("textures");

    assertTrue(textures.has("particle"));
    for (final JsonObject element : elementsOf(model)) {
      for (final JsonElement face : facesOf(element)) {
        final String slot = face.getAsJsonObject().get("texture").getAsString();
        assertTrue(textures.has(slot.substring(1)), slot);
      }
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("models")
  @DisplayName("every texture of ours that a prop draws ships with the mod")
  void everyTextureOfOursShips(final Path file) throws IOException {
    for (final JsonElement texture : read(file).getAsJsonObject("textures").asMap().values()) {
      final Identifier id = Identifier.of(texture.getAsString());
      if (id.getNamespace().equals(HeistCraft.MOD_ID)) {
        assertTrue(
            Files.exists(ASSETS.resolve("textures").resolve(id.getPath() + ".png")), id.toString());
      }
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("itemsOfOneBlock")
  @DisplayName("a prop made of one block is held as that block")
  void aPropOfOneBlockIsHeldAsThatBlock(final String name) throws IOException {
    final String parent =
        read(MODELS.resolve("item").resolve(name + ".json")).get("parent").getAsString();

    assertEquals(HeistCraft.MOD_ID + ":block/" + name, parent);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("sources")
  @DisplayName("every prop keeps the Blockbench project it was exported from")
  void everyPropKeepsItsProject(final String name) {
    assertTrue(Files.exists(SOURCES.resolve(name + ".bbmodel")));
  }
}
