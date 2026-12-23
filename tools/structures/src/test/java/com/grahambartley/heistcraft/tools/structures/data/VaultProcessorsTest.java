package com.grahambartley.heistcraft.tools.structures.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class VaultProcessorsTest {

  @TempDir Path root;

  @Test
  void writesSevenProcessorLists() {
    final OutputTree out = new OutputTree(root);
    VaultProcessors.write(new WorldgenData(out));
    assertEquals(7, out.written().size());
  }

  @Test
  void writesProbabilitiesAsShortestFloats() throws IOException {
    VaultProcessors.write(new WorldgenData(new OutputTree(root)));
    final String text =
        Files.readString(root.resolve("worldgen/processor_list/vault/worn_road.json"));
    assertTrue(text.contains("\"probability\": 0.15"));
    assertTrue(text.contains("\"probability\": 0.08"));
  }

  @Test
  void aPierLadderFloodsOnlyWhereItStandsInWater() throws IOException {
    VaultProcessors.write(new WorldgenData(new OutputTree(root)));
    final JsonArray rules =
        JsonParser.parseString(
                Files.readString(
                    root.resolve("worldgen/processor_list/vault/salt_worn_timber.json")))
            .getAsJsonObject()
            .getAsJsonArray("processors")
            .get(0)
            .getAsJsonObject()
            .getAsJsonArray("rules");
    final JsonObject flood = rules.get(rules.size() - 1).getAsJsonObject();
    assertEquals(
        "minecraft:ladder", flood.getAsJsonObject("input_predicate").get("block").getAsString());
    assertEquals(
        "minecraft:water", flood.getAsJsonObject("location_predicate").get("block").getAsString());
    final JsonObject state = flood.getAsJsonObject("output_state").getAsJsonObject("Properties");
    assertEquals("true", state.get("waterlogged").getAsString());
    assertEquals("north", state.get("facing").getAsString());
  }
}
