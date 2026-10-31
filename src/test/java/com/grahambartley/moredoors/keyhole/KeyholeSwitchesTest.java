package com.grahambartley.moredoors.keyhole;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.lock.LockMetal;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class KeyholeSwitchesTest {

  private static final Path RESOURCES = Path.of("src/main/resources");
  private static final Path ASSETS = RESOURCES.resolve("assets/more-doors");
  private static final Path DATA = RESOURCES.resolve("data/more-doors");
  private static final int MOUNTINGS = 12;
  private static final int POWER_STATES = 2;

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("every metal ships a plate, a recipe and a drop")
  void everyMetalShips(final LockMetal metal) throws IOException {
    final String name = KeyholeSwitches.nameOf(metal);
    Stream.of(
            ASSETS.resolve("blockstates/" + name + ".json"),
            ASSETS.resolve("models/block/" + name + ".json"),
            ASSETS.resolve("models/block/" + name + "_on.json"),
            ASSETS.resolve("models/item/" + name + ".json"),
            DATA.resolve("loot_table/blocks/" + name + ".json"),
            DATA.resolve("recipe/" + name + ".json"),
            DATA.resolve("advancement/recipes/misc/" + name + ".json"))
        .forEach(file -> assertTrue(Files.exists(file), file + " should ship"));
    assertTrue(EnglishText.hasTextFor("block.more-doors." + name));
    assertEquals(
        MOUNTINGS * POWER_STATES,
        JsonParser.parseString(Files.readString(ASSETS.resolve("blockstates/" + name + ".json")))
            .getAsJsonObject()
            .getAsJsonObject("variants")
            .size());
  }
}
