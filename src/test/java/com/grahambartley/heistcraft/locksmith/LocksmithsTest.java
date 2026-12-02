package com.grahambartley.heistcraft.locksmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.EnglishText;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class LocksmithsTest {

  private static final Path RESOURCES = Path.of("src/main/resources");
  private static final Path ASSETS = RESOURCES.resolve("assets/heistcraft");
  private static final Path DATA = RESOURCES.resolve("data/heistcraft");

  private static Stream<Path> shippedFiles() {
    return Stream.of(
        ASSETS.resolve("blockstates/locksmith_bench.json"),
        ASSETS.resolve("models/block/locksmith_bench.json"),
        ASSETS.resolve("models/item/locksmith_bench.json"),
        ASSETS.resolve("textures/entity/villager/profession/locksmith.png"),
        ASSETS.resolve("textures/entity/zombie_villager/profession/locksmith.png"),
        DATA.resolve("loot_table/blocks/locksmith_bench.json"),
        DATA.resolve("recipe/locksmith_bench.json"),
        DATA.resolve("advancement/recipes/misc/locksmith_bench.json"),
        DATA.resolve("advancement/trade_secrets.json"),
        DATA.resolve("advancement/master_craftsman.json"),
        RESOURCES.resolve("data/minecraft/tags/point_of_interest_type/acquirable_job_site.json"));
  }

  @ParameterizedTest
  @MethodSource("shippedFiles")
  @DisplayName("everything the locksmith needs ships with the mod")
  void shipsItsFiles(final Path file) {
    assertTrue(Files.exists(file), file + " is missing");
  }

  @Test
  @DisplayName("the recipe is two iron ingots and a lockpick over three planks")
  void recipeMatchesTheBrief() throws IOException {
    final JsonObject recipe =
        JsonParser.parseString(Files.readString(DATA.resolve("recipe/locksmith_bench.json")))
            .getAsJsonObject();

    assertEquals("[\"ILI\",\"PPP\"]", recipe.get("pattern").toString());
    assertEquals(
        "heistcraft:lockpick",
        recipe.getAsJsonObject("key").getAsJsonObject("L").get("item").getAsString());
  }

  @Test
  @DisplayName("the villager and the block have English names")
  void namesAreInEnglish() {
    final JsonObject english = EnglishText.shipped();

    assertEquals("Locksmith", english.get("entity.minecraft.villager.locksmith").getAsString());
    assertEquals(
        "Locksmith's Bench", english.get("block.heistcraft.locksmith_bench").getAsString());
  }
}
