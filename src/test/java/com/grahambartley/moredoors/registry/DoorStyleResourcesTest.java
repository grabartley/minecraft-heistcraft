package com.grahambartley.moredoors.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.art.ShippedSprite;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.Block;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorStyleResourcesTest {

  private static final Path LANG =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets/more-doors/lang/en_us.json");
  private static final int VARIANTS_PER_DOOR = 192;
  private static final List<String> MINEABLE_TAGS = List.of("mineable/axe", "mineable/pickaxe");
  private static final String MODEL_PREFIX = "more-doors:block/";

  private static List<String> styles() {
    return ModDoors.DEFINITIONS.stream().map(DoorDefinition::name).toList();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a declared style ships every resource it needs to appear in the world")
  void aDeclaredStyleShipsEveryResourceItNeeds(final String style) {
    final List<Path> missing = new DoorStyleResources(style).missingFiles();

    assertTrue(missing.isEmpty(), style + " is missing " + missing);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a shipped texture still matches the text source it was generated from")
  void aShippedTextureStillMatchesItsSource(final String style) throws IOException {
    for (final ShippedSprite sprite : new DoorStyleResources(style).sprites()) {
      final Optional<String> mismatch = sprite.firstMismatch();

      assertTrue(mismatch.isEmpty(), mismatch.orElse(""));
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a declared style has a name a player can read")
  void aDeclaredStyleHasATranslatedName(final String style) throws IOException {
    final JsonObject lang =
        new Gson().fromJson(Files.readString(LANG, StandardCharsets.UTF_8), JsonObject.class);
    final String key = new DoorStyleResources(style).translationKey();

    assertTrue(lang.has(key), LANG + " has no " + key);
    assertFalse(lang.get(key).getAsString().isBlank(), key + " is blank");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a declared style is a door to the game, as a block and as an item")
  void aDeclaredStyleIsTaggedAsADoor(final String style) throws IOException {
    final DoorStyleResources resources = new DoorStyleResources(style);

    assertTrue(
        VanillaTagFile.block("doors").contains(resources.id()),
        style + " is missing from the block doors tag");
    assertTrue(
        VanillaTagFile.item("doors").contains(resources.id()),
        style + " is missing from the item doors tag");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a declared style is mined with exactly one tool, so it never mines at hand speed")
  void aDeclaredStyleIsMinedWithExactlyOneTool(final String style) throws IOException {
    final String id = new DoorStyleResources(style).id();
    final List<String> claiming = new ArrayList<>();
    for (final String tag : MINEABLE_TAGS) {
      if (VanillaTagFile.block(tag).contains(id)) {
        claiming.add(tag);
      }
    }

    assertEquals(1, claiming.size(), style + " is claimed by " + claiming);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a style that burns is furnace fuel like every other wooden door")
  void aStyleThatBurnsIsFurnaceFuel(final String style) throws IOException {
    final DoorDefinition definition =
        ModDoors.DEFINITIONS.stream()
            .filter(entry -> entry.name().equals(style))
            .findFirst()
            .orElseThrow();
    final boolean burnable =
        new Block(definition.blockSettings().get()).getDefaultState().isBurnable();

    assertEquals(
        burnable,
        VanillaTagFile.item("wooden_doors").contains(new DoorStyleResources(style).id()),
        style
            + (burnable ? " burns but is not furnace fuel" : " does not burn but is furnace fuel"));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("every blockstate variant a door can reach names a model that ships")
  void everyBlockstateVariantNamesAModelThatShips(final String style) throws IOException {
    final DoorStyleResources resources = new DoorStyleResources(style);
    final JsonObject variants =
        new Gson()
            .fromJson(
                Files.readString(resources.blockstate(), StandardCharsets.UTF_8), JsonObject.class)
            .getAsJsonObject("variants");

    assertEquals(
        VARIANTS_PER_DOOR,
        variants.size(),
        style + " should cover facing, segment, column, hinge, and open");
    for (final String key : variants.keySet()) {
      final String model = variants.getAsJsonObject(key).get("model").getAsString();

      assertTrue(
          model.startsWith(MODEL_PREFIX),
          style + " variant " + key + " points outside this mod's block models: " + model);
      final Path path = resources.blockModel(model.substring(MODEL_PREFIX.length()));
      assertTrue(Files.isRegularFile(path), style + " variant " + key + " wants " + path);
    }
  }
}
