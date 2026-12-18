package com.grahambartley.heistcraft.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.dye.DoorDye;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.block.Block;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorStyleResourcesTest {

  private static final Path LANG =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets/heistcraft/lang/en_us.json");
  private static final List<String> MINEABLE_TAGS = List.of("mineable/axe", "mineable/pickaxe");
  private static final String MODEL_PREFIX = "heistcraft:block/";

  private static List<DoorStyleResources> styles() {
    return ModDoors.DEFINITIONS.stream().map(DoorStyleResources::forDefinition).toList();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a declared style ships every resource it needs to appear in the world")
  void aDeclaredStyleShipsEveryResourceItNeeds(final DoorStyleResources resources) {
    final List<Path> missing = resources.missingFiles();

    assertTrue(missing.isEmpty(), resources.style() + " is missing " + missing);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a declared style has a name a player can read")
  void aDeclaredStyleHasATranslatedName(final DoorStyleResources resources) throws IOException {
    final JsonObject lang =
        new Gson().fromJson(Files.readString(LANG, StandardCharsets.UTF_8), JsonObject.class);
    final String key = resources.translationKey();

    assertTrue(lang.has(key), LANG + " has no " + key);
    assertFalse(lang.get(key).getAsString().isBlank(), key + " is blank");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a declared style is a door to the game, as a block and as an item")
  void aDeclaredStyleIsTaggedAsADoor(final DoorStyleResources resources) throws IOException {
    assertTrue(
        VanillaTagFile.block("doors").contains(resources.id()),
        resources.style() + " is missing from the block doors tag");
    assertTrue(
        VanillaTagFile.item("doors").contains(resources.id()),
        resources.style() + " is missing from the item doors tag");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a declared style is mined with exactly one tool, so it never mines at hand speed")
  void aDeclaredStyleIsMinedWithExactlyOneTool(final DoorStyleResources resources)
      throws IOException {
    final String id = resources.id();
    final List<String> claiming = new ArrayList<>();
    for (final String tag : MINEABLE_TAGS) {
      if (VanillaTagFile.block(tag).contains(id)) {
        claiming.add(tag);
      }
    }

    assertEquals(1, claiming.size(), resources.style() + " is claimed by " + claiming);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a style that burns is furnace fuel like every other wooden door")
  void aStyleThatBurnsIsFurnaceFuel(final DoorStyleResources resources) throws IOException {
    final DoorDefinition definition =
        ModDoors.DEFINITIONS.stream()
            .filter(entry -> entry.name().equals(resources.style()))
            .findFirst()
            .orElseThrow();
    final boolean burnable =
        new Block(definition.blockSettings().get()).getDefaultState().isBurnable();

    assertEquals(
        burnable,
        VanillaTagFile.item("wooden_doors").contains(resources.id()),
        resources.style()
            + (burnable ? " burns but is not furnace fuel" : " does not burn but is furnace fuel"));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("every blockstate variant a door can reach names a model that ships")
  void everyBlockstateVariantNamesAModelThatShips(final DoorStyleResources resources)
      throws IOException {
    final JsonObject variants =
        new Gson()
            .fromJson(
                Files.readString(resources.blockstate(), StandardCharsets.UTF_8), JsonObject.class)
            .getAsJsonObject("variants");

    assertEquals(
        resources.variantCount(),
        variants.size(),
        resources.style() + " should cover every state it can reach");
    for (final String key : variants.keySet()) {
      final String model = variants.getAsJsonObject(key).get("model").getAsString();

      assertTrue(
          model.startsWith(MODEL_PREFIX),
          resources.style()
              + " variant "
              + key
              + " points outside this mod's block models: "
              + model);
      final Path path = resources.blockModel(model.substring(MODEL_PREFIX.length()));
      assertTrue(
          Files.isRegularFile(path), resources.style() + " variant " + key + " wants " + path);
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a frame end stops short of a door's outer edge, so it never meets a wall's face")
  void aFrameEndStopsShortOfTheOuterEdge(final DoorStyleResources resources) throws IOException {
    final Path model = resources.blockModel(resources.style() + "_bottom_only_left");
    if (!Files.isRegularFile(model)) {
      return;
    }
    final JsonObject document =
        new Gson().fromJson(Files.readString(model, StandardCharsets.UTF_8), JsonObject.class);
    for (final var element : document.getAsJsonArray("elements")) {
      final JsonObject cube = element.getAsJsonObject();
      final JsonObject faces = cube.getAsJsonObject("faces");
      final double outerFace = cube.getAsJsonArray("from").get(0).getAsDouble();
      if (cube.has("rotation") || outerFace >= 0.0) {
        continue;
      }
      final double north = cube.getAsJsonArray("from").get(2).getAsDouble();
      final double south = cube.getAsJsonArray("to").get(2).getAsDouble();
      assertFalse(faces.has("north") && north == 0.0, model + " touches the wall at " + cube);
      assertFalse(faces.has("south") && south == 16.0, model + " touches the wall at " + cube);
    }
  }

  @Test
  @DisplayName("the bookshelf door draws the vanilla bookshelf and ships no texture of its own")
  void theBookshelfDoorDrawsTheVanillaBookshelf() throws IOException {
    final DoorStyleResources bookshelf =
        new DoorStyleResources("bookshelf_door", DoorKind.BOOKSHELF);

    assertEquals(
        "minecraft:block/bookshelf",
        new Gson()
            .fromJson(
                Files.readString(bookshelf.blockModel("bookshelf_door_closed")), JsonObject.class)
            .get("parent")
            .getAsString());
    for (final Path model : bookshelf.blockModels()) {
      final List<String> textures = DoorStyleResources.texturesNamedBy(model);
      assertTrue(
          textures.isEmpty() || textures.contains("minecraft:block/bookshelf"),
          model + " should draw a bookshelf");
      assertTrue(
          textures.stream()
              .filter(texture -> texture.startsWith("heistcraft:"))
              .allMatch("heistcraft:block/door_hardware"::equals),
          model + " should ship no texture of its own");
    }
    assertEquals(
        List.of(
            DoorStyleResources.RESOURCE_ROOT.resolve(
                "assets/heistcraft/textures/block/door_hardware.png"),
            DoorStyleResources.RESOURCE_ROOT.resolve(
                "assets/heistcraft/textures/item/bookshelf_door.png")),
        bookshelf.textures());
  }

  private static List<DoorDye> dyes() {
    return List.of(DoorDye.values());
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("dyes")
  @DisplayName("each stained glass colour draws the vanilla glass of that colour")
  void eachStainedGlassColourDrawsTheVanillaGlass(final DoorDye dye) {
    final String expected =
        dye == DoorDye.UNDYED
            ? "minecraft:block/glass"
            : "minecraft:block/" + dye.asString() + "_stained_glass";
    final String folder = dye == DoorDye.UNDYED ? "stained_glass_door" : dye.asString();
    final List<Path> pieces =
        new DoorStyleResources("stained_glass_door", DoorKind.DYED)
            .leafPieces().stream()
                .filter(piece -> piece.getParent().getFileName().toString().equals(folder))
                .toList();

    assertFalse(pieces.isEmpty(), "no pieces for " + dye);
    final Set<String> glass = new TreeSet<>();
    for (final Path piece : pieces) {
      DoorStyleResources.texturesNamedBy(piece).stream()
          .filter(texture -> texture.startsWith("minecraft:") && texture.endsWith("glass"))
          .forEach(glass::add);
    }
    assertEquals(Set.of(expected), glass, dye + " draws other glass");
  }
}
