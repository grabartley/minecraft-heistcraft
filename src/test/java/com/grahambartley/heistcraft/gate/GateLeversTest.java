package com.grahambartley.heistcraft.gate;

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

class GateLeversTest {

  private static final Path RESOURCES = Path.of("src/main/resources");
  private static final Path ASSETS = RESOURCES.resolve("assets/heistcraft");
  private static final Path DATA = RESOURCES.resolve("data/heistcraft");
  private static final int FACES = 3;
  private static final int FACINGS = 4;

  private static Stream<Path> shippedFiles() {
    return Stream.of(
        ASSETS.resolve("blockstates/gate_lever.json"),
        ASSETS.resolve("models/block/gate_lever.json"),
        ASSETS.resolve("models/block/mechanism/gate_lever_handle.json"),
        ASSETS.resolve("models/item/gate_lever.json"),
        DATA.resolve("loot_table/blocks/gate_lever.json"),
        DATA.resolve("recipe/gate_lever.json"),
        DATA.resolve("advancement/recipes/misc/gate_lever.json"),
        DATA.resolve("advancement/gatekeeper.json"));
  }

  @ParameterizedTest
  @MethodSource("shippedFiles")
  @DisplayName("everything the lever needs ships with the mod")
  void filesShip(final Path file) {
    assertTrue(Files.exists(file), file + " should ship");
  }

  @Test
  @DisplayName("the block state covers every way a lever can be mounted")
  void blockStateCoversEveryMounting() throws IOException {
    final JsonObject states =
        JsonParser.parseString(Files.readString(ASSETS.resolve("blockstates/gate_lever.json")))
            .getAsJsonObject()
            .getAsJsonObject("variants");

    assertEquals(FACES * FACINGS, states.size());
  }

  @Test
  @DisplayName("the lever has an English name")
  void hasAName() {
    assertTrue(EnglishText.hasTextFor("block.heistcraft.gate_lever"));
  }
}
