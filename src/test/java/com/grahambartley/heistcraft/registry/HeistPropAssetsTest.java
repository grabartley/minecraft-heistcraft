package com.grahambartley.heistcraft.registry;

import static com.grahambartley.heistcraft.registry.VanillaMaterialTexturesTest.elementsOf;
import static com.grahambartley.heistcraft.registry.VanillaMaterialTexturesTest.modelAt;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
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
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class HeistPropAssetsTest {

  private static final Path ASSETS =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets").resolve(HeistCraft.MOD_ID);
  private static final Path MODELS = ASSETS.resolve("models");
  private static final Path SOURCES = Path.of("tools/models/props");
  private static final double LOWEST = -16;
  private static final double HIGHEST = 32;
  private static final double TILE = 16;

  private static final String PROJECT_ENDING = ".bbmodel";
  private static final String ITEM_ENDING = "_item";
  private static final Set<Double> ANGLES = Set.of(-45.0, -22.5, 0.0, 22.5, 45.0);
  private static final double ROUNDING = 0.001;

  static Stream<Path> projects() throws IOException {
    try (Stream<Path> files = Files.list(SOURCES)) {
      return files
          .filter(file -> file.toString().endsWith(PROJECT_ENDING))
          .sorted()
          .toList()
          .stream();
    }
  }

  static Stream<Path> models() throws IOException {
    return projects().map(HeistPropAssetsTest::modelOf);
  }

  private static Path modelOf(final Path project) {
    final String name = project.getFileName().toString().replace(PROJECT_ENDING, "");
    if (name.endsWith(ITEM_ENDING)) {
      return MODELS.resolve("item").resolve(name.replace(ITEM_ENDING, "") + ".json");
    }
    final Path block = MODELS.resolve("block").resolve(name + ".json");
    return Files.exists(block) ? block : MODELS.resolve("entity").resolve(name + ".json");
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

  private static boolean isTurned(final double[] turn) {
    return Arrays.stream(turn).anyMatch(angle -> angle != 0);
  }

  private static double numberOr(final JsonObject face, final String key, final double fallback) {
    return face.has(key) ? face.get(key).getAsDouble() : fallback;
  }

  private static String textureOf(final JsonObject model, final JsonObject face) {
    final String slot = face.get("texture").getAsString().substring(1);
    return model.getAsJsonObject("textures").get(slot).getAsString();
  }

  private static String textureInProject(final JsonObject project, final JsonObject face) {
    final JsonObject texture =
        project.getAsJsonArray("textures").get(face.get("texture").getAsInt()).getAsJsonObject();
    return texture.get("namespace").getAsString()
        + ":"
        + texture.get("folder").getAsString()
        + "/"
        + texture.get("name").getAsString().replace(".png", "");
  }

  private static Map<String, JsonObject> drawnFacesInProject(final JsonObject cube) {
    final Map<String, JsonObject> drawn = new TreeMap<>();
    cube.getAsJsonObject("faces")
        .asMap()
        .forEach(
            (side, face) -> {
              if (!face.getAsJsonObject().get("texture").isJsonNull()) {
                drawn.put(side, face.getAsJsonObject());
              }
            });
    return drawn;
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

  @ParameterizedTest(name = "{0}")
  @MethodSource("projects")
  @DisplayName("every prop is the same shape as its Blockbench project")
  void everyPropMatchesItsProject(final Path file) throws IOException {
    final JsonObject project = modelAt(file);
    final JsonObject model = modelAt(modelOf(file));
    final List<JsonObject> drawn = cubesOf(project);
    final List<JsonObject> shipped = cubesOf(model);

    assertEquals(drawn.size(), shipped.size());
    for (int i = 0; i < drawn.size(); i++) {
      assertSameCube(project, drawn.get(i), model, shipped.get(i));
    }
  }

  private static void assertSameCube(
      final JsonObject project,
      final JsonObject drawn,
      final JsonObject model,
      final JsonObject shipped) {
    final String name = drawn.get("name").getAsString();
    assertArrayEquals(numbers(drawn.get("from")), numbers(shipped.get("from")), ROUNDING, name);
    assertArrayEquals(numbers(drawn.get("to")), numbers(shipped.get("to")), ROUNDING, name);

    final double[] turn = drawn.has("rotation") ? numbers(drawn.get("rotation")) : new double[3];
    assertArrayEquals(turn, turnOf(shipped), ROUNDING, name);
    if (isTurned(turn)) {
      final JsonElement origin = shipped.getAsJsonObject("rotation").get("origin");
      assertArrayEquals(numbers(drawn.get("origin")), numbers(origin), ROUNDING, name);
    }

    final Map<String, JsonObject> drawnFaces = drawnFacesInProject(drawn);
    final JsonObject shippedFaces = shipped.getAsJsonObject("faces");
    assertEquals(drawnFaces.keySet(), new TreeSet<>(shippedFaces.keySet()), name);
    drawnFaces.forEach(
        (side, face) -> {
          final JsonObject shippedFace = shippedFaces.getAsJsonObject(side);
          final String where = name + " " + side;
          assertArrayEquals(
              numbers(face.get("uv")), numbers(shippedFace.get("uv")), ROUNDING, where);
          assertEquals(
              numberOr(face, "rotation", 0), numberOr(shippedFace, "rotation", 0), ROUNDING, where);
          assertEquals(textureInProject(project, face), textureOf(model, shippedFace), where);
        });
  }
}
