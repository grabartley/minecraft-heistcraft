package com.grahambartley.heistcraft.registry;

import static com.grahambartley.heistcraft.registry.ModelFiles.elementsOf;
import static com.grahambartley.heistcraft.registry.ModelFiles.modelAt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.grahambartley.heistcraft.HeistCraft;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class HeistPropAssetsTest {

  private static final Path ASSETS =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets").resolve(HeistCraft.MOD_ID);
  private static final Path MODELS = ASSETS.resolve("models");
  private static final double LOWEST = -16;
  private static final double HIGHEST = 32;
  private static final double TILE = 16;

  private static final Set<Double> ANGLES = Set.of(-45.0, -22.5, 0.0, 22.5, 45.0);
  private static final List<String> PROPS =
      List.of(
          "block/combination_safe",
          "block/combination_safe_dial",
          "block/combination_safe_door",
          "block/combination_safe_handle",
          "block/contract_board",
          "block/gun_rack",
          "block/gunsmith_bench",
          "block/ledger_eye",
          "block/ledger_eye_head",
          "block/ledger_eye_head_off",
          "block/ledger_eye_yoke",
          "block/plan_board",
          "block/plan_board_planned",
          "block/planning_table",
          "block/portcullis_winch",
          "block/portcullis_winch_crank",
          "block/prize_chest",
          "block/prize_chest_lid",
          "block/prize_chest_lid_open",
          "block/prize_chest_light",
          "block/prize_chest_ring",
          "block/relic_case_bottom",
          "block/relic_case_top",
          "block/relic_case_top_open",
          "block/safe_house_bed_foot",
          "block/safe_house_bed_head",
          "entity/bullion_cart",
          "entity/guard_cart",
          "entity/horse_bridle",
          "entity/horse_bridle_plume",
          "entity/horse_harness",
          "entity/rail_cart_wheelset",
          "entity/tax_wagon",
          "entity/tax_wagon_pole",
          "entity/tax_wagon_wheel_back",
          "entity/tax_wagon_wheel_front",
          "item/combination_safe",
          "item/ledger_eye",
          "item/portcullis_winch",
          "item/relic_case",
          "item/safe_house_bed");

  static Stream<Path> models() {
    return PROPS.stream().map(prop -> MODELS.resolve(prop + ".json"));
  }

  static Stream<Path> itemsOfOneBlock() throws IOException {
    final List<Path> items = new ArrayList<>();
    for (final Path model : models().toList()) {
      final Path item = MODELS.resolve("item").resolve(model.getFileName());
      if (model.startsWith(MODELS.resolve("block"))
          && Files.exists(item)
          && !modelAt(item).has("elements")) {
        items.add(item);
      }
    }
    return items.stream();
  }

  private static List<JsonObject> cubesOf(final JsonObject model) {
    return elementsOf(model).map(JsonElement::getAsJsonObject).toList();
  }

  private static Collection<JsonElement> facesOf(final JsonObject element) {
    return element.getAsJsonObject("faces").asMap().values();
  }

  private static double[] numbers(final JsonElement array) {
    return array.getAsJsonArray().asList().stream().mapToDouble(JsonElement::getAsDouble).toArray();
  }

  private static double[] turnOf(final JsonObject cube) {
    final double[] turn = new double[3];
    if (cube.has("rotation")) {
      final JsonObject rotation = cube.getAsJsonObject("rotation");
      turn["xyz".indexOf(rotation.get("axis").getAsString())] = rotation.get("angle").getAsDouble();
    }
    return turn;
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
    final List<JsonObject> elements = cubesOf(modelAt(file));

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
  @DisplayName("every cube of a prop turns by an angle the game allows")
  void everyCubeTurnsByAnAllowedAngle(final Path file) throws IOException {
    for (final JsonObject cube : cubesOf(modelAt(file))) {
      for (final double angle : turnOf(cube)) {
        assertTrue(ANGLES.contains(angle), cube.toString());
      }
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("models")
  @DisplayName("every face of a prop names a texture slot the model fills")
  void everyFaceNamesAFilledSlot(final Path file) throws IOException {
    final JsonObject model = modelAt(file);
    final JsonObject textures = model.getAsJsonObject("textures");

    assertTrue(textures.has("particle"));
    for (final JsonObject element : cubesOf(model)) {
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
    for (final JsonElement texture : modelAt(file).getAsJsonObject("textures").asMap().values()) {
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
  void aPropOfOneBlockIsHeldAsThatBlock(final Path item) throws IOException {
    final String name = item.getFileName().toString().replace(".json", "");

    assertEquals(HeistCraft.MOD_ID + ":block/" + name, modelAt(item).get("parent").getAsString());
  }
}
