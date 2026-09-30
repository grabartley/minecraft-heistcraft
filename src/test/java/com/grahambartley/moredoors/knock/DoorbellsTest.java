package com.grahambartley.moredoors.knock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.moredoors.EnglishText;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class DoorbellsTest {

  private static final Path RESOURCES = Path.of("src/main/resources");
  private static final Path ASSETS = RESOURCES.resolve("assets/more-doors");
  private static final Path DATA = RESOURCES.resolve("data/more-doors");
  private static final int FACES = 3;
  private static final int FACINGS = 4;
  private static final int PRESS_STATES = 2;

  private static JsonObject json(final Path path) {
    try {
      return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    } catch (final IOException ex) {
      throw new UncheckedIOException("Could not read " + path, ex);
    }
  }

  private static Path modelFile(final String modelId) {
    return ASSETS.resolve("models").resolve(modelId.replace("more-doors:", "") + ".json");
  }

  private static Stream<Path> shippedFiles() {
    return Stream.of(
        ASSETS.resolve("blockstates/doorbell.json"),
        ASSETS.resolve("models/item/doorbell.json"),
        ASSETS.resolve("textures/block/doorbell.png"),
        ASSETS.resolve("textures/item/doorbell.png"),
        DATA.resolve("loot_table/blocks/doorbell.json"),
        DATA.resolve("recipe/doorbell.json"),
        DATA.resolve("advancement/recipes/redstone/doorbell.json"));
  }

  @ParameterizedTest
  @MethodSource("shippedFiles")
  @DisplayName("the doorbell ships every file a placeable, craftable block needs")
  void shipsEveryFile(final Path file) {
    assertTrue(Files.isRegularFile(file), "Missing " + file);
  }

  @Test
  @DisplayName("every placement and press state names a model that ships")
  void everyVariantNamesAShippedModel() {
    final JsonObject variants =
        json(ASSETS.resolve("blockstates/doorbell.json")).getAsJsonObject("variants");

    assertEquals(FACES * FACINGS * PRESS_STATES, variants.size());
    for (final Map.Entry<String, JsonElement> variant : variants.entrySet()) {
      final String model = variant.getValue().getAsJsonObject().get("model").getAsString();
      assertTrue(Files.isRegularFile(modelFile(model)), variant.getKey() + " names " + model);
      assertEquals(
          variant.getKey().contains("powered=true"),
          model.endsWith("_pressed"),
          variant.getKey()
              + " should show the button "
              + (model.endsWith("_pressed") ? "in" : "out"));
    }
  }

  @Test
  @DisplayName("broken, a doorbell drops itself unless an explosion took it")
  void dropsItself() {
    final JsonObject pool =
        json(DATA.resolve("loot_table/blocks/doorbell.json"))
            .getAsJsonArray("pools")
            .get(0)
            .getAsJsonObject();

    assertEquals(
        "more-doors:doorbell",
        pool.getAsJsonArray("entries").get(0).getAsJsonObject().get("name").getAsString());
    assertEquals(
        "minecraft:survives_explosion",
        pool.getAsJsonArray("conditions").get(0).getAsJsonObject().get("condition").getAsString());
  }

  @Test
  @DisplayName("a pickaxe is the right tool for a copper doorbell")
  void mineableWithAPickaxe() {
    assertTrue(
        json(RESOURCES.resolve("data/minecraft/tags/block/mineable/pickaxe.json"))
            .getAsJsonArray("values")
            .toString()
            .contains("\"more-doors:doorbell\""));
  }

  @Test
  @DisplayName("the recipe makes a doorbell and the advancement unlocks that recipe")
  void recipeAndUnlockAgree() {
    assertEquals(
        "more-doors:doorbell",
        json(DATA.resolve("recipe/doorbell.json"))
            .getAsJsonObject("result")
            .get("id")
            .getAsString());
    assertEquals(
        "more-doors:doorbell",
        json(DATA.resolve("advancement/recipes/redstone/doorbell.json"))
            .getAsJsonObject("rewards")
            .getAsJsonArray("recipes")
            .get(0)
            .getAsString());
  }

  @Test
  @DisplayName("the doorbell has an English name and a message for when it is switched off")
  void hasEnglishText() {
    assertTrue(EnglishText.hasTextFor("block.more-doors.doorbell"));
    assertTrue(EnglishText.hasTextFor(DoorbellRinging.DISABLED_KEY));
  }

  @Test
  @DisplayName("the doorbell is registered under the mod's namespace as doorbell")
  void idIsNamespaced() {
    assertEquals("more-doors:doorbell", Doorbells.ID.toString());
  }
}
