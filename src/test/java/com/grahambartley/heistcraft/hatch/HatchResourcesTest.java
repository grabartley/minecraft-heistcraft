package com.grahambartley.heistcraft.hatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.HeistCraft;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class HatchResourcesTest {

  private static final Path ROOT = Path.of("src/main/resources");
  private static final Path ASSETS = ROOT.resolve("assets").resolve(HeistCraft.MOD_ID);
  private static final Path DATA = ROOT.resolve("data").resolve(HeistCraft.MOD_ID);
  private static final int SLICED_VARIANTS = 4 * 4 * 4 * 2;
  private static final int COMPOSED_VARIANTS = 4 * 2;
  private static final String MOD_PREFIX = HeistCraft.MOD_ID + ":";

  static Stream<HatchDefinition> hatches() {
    return ModHatches.DEFINITIONS.stream();
  }

  private static JsonObject read(final Path path) throws IOException {
    return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
  }

  @ParameterizedTest
  @MethodSource("hatches")
  @DisplayName("every blockstate variant names a model that ships")
  void variantsNameShippedModels(final HatchDefinition hatch) throws IOException {
    final JsonObject variants =
        read(ASSETS.resolve("blockstates").resolve(hatch.name() + ".json"))
            .getAsJsonObject("variants");

    final boolean composed =
        Files.exists(ASSETS.resolve("door_leaves").resolve(hatch.name() + ".json"));
    assertEquals(composed ? COMPOSED_VARIANTS : SLICED_VARIANTS, variants.size());
    for (final String key : variants.keySet()) {
      final String model =
          variants.getAsJsonObject(key).get("model").getAsString().substring(MOD_PREFIX.length());
      assertTrue(Files.exists(ASSETS.resolve("models").resolve(model + ".json")), model);
    }
  }

  @ParameterizedTest
  @MethodSource("hatches")
  @DisplayName("every hatch ships an item, recipe, loot table, and unlock")
  void shipsItsData(final HatchDefinition hatch) {
    for (final Path path :
        List.of(
            ASSETS.resolve("models/item").resolve(hatch.name() + ".json"),
            DATA.resolve("recipe").resolve(hatch.name() + ".json"),
            DATA.resolve("loot_table/blocks").resolve(hatch.name() + ".json"),
            DATA.resolve("advancement/recipes/redstone").resolve(hatch.name() + ".json"))) {
      assertTrue(Files.exists(path), path.toString());
    }
  }

  @ParameterizedTest
  @MethodSource("hatches")
  @DisplayName("a hatch's loot table is empty, because the dismantler drops it")
  void lootTableIsEmpty(final HatchDefinition hatch) throws IOException {
    assertTrue(
        read(DATA.resolve("loot_table/blocks").resolve(hatch.name() + ".json"))
            .getAsJsonArray("pools")
            .isEmpty());
  }

  @ParameterizedTest
  @MethodSource("hatches")
  @DisplayName("every hatch has a name, and is worked by a tool")
  void hasANameAndATool(final HatchDefinition hatch) throws IOException {
    final JsonObject lang = read(ASSETS.resolve("lang/en_us.json"));
    final String id = hatch.id().toString();
    final Path tags = ROOT.resolve("data/minecraft/tags/block/mineable");

    assertTrue(lang.has("block." + HeistCraft.MOD_ID + "." + hatch.name()));
    assertTrue(
        Files.readString(tags.resolve("axe.json")).contains(id)
            || Files.readString(tags.resolve("pickaxe.json")).contains(id));
  }

  @ParameterizedTest
  @MethodSource("hatches")
  @DisplayName("a hatch recipe does not take a vanilla shape")
  void recipeShapeIsItsOwn(final HatchDefinition hatch) throws IOException {
    final String pattern =
        read(DATA.resolve("recipe").resolve(hatch.name() + ".json"))
            .getAsJsonArray("pattern")
            .toString();

    assertFalse(pattern.contains("\"XXX\",\"XXX\""));
  }
}
