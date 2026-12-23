package com.grahambartley.heistcraft.tools.structures.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultPlacementsTest {

  @TempDir Path root;

  @ParameterizedTest
  @CsvSource({
    "worldgen/structure, 11",
    "worldgen/structure_set, 6",
    "tags/worldgen/structure, 6",
    "tags/worldgen/biome/has_structure, 11",
    "heistcraft/vault_type, 6"
  })
  void writesEveryVaultPlacement(final String folder, final long files) throws IOException {
    final OutputTree out = new OutputTree(root);
    VaultPlacements.write(new WorldgenData(out));
    assertEquals(files, out.written().stream().filter(f -> f.startsWith(folder + "/")).count());
  }

  @Test
  void aStructureAndItsSetNameTheirVaultType() throws IOException {
    VaultPlacements.write(new WorldgenData(new OutputTree(root)));
    assertEquals(
        "heistcraft:bank",
        JsonParser.parseString(
                Files.readString(root.resolve("worldgen/structure/bank_desert.json")))
            .getAsJsonObject()
            .get("vault")
            .getAsString());
    assertEquals(
        "heistcraft:bank",
        JsonParser.parseString(Files.readString(root.resolve("worldgen/structure_set/bank.json")))
            .getAsJsonObject()
            .getAsJsonObject("placement")
            .get("vault")
            .getAsString());
  }

  @Test
  void theBankLocksItsLevelsAndDropsSealsWithoutAReserve() throws IOException {
    VaultPlacements.write(new WorldgenData(new OutputTree(root)));
    final JsonObject bank =
        JsonParser.parseString(Files.readString(root.resolve("heistcraft/vault_type/bank.json")))
            .getAsJsonObject();
    assertEquals(JsonParser.parseString("[\"gold\", \"iron\", \"diamond\"]"), bank.get("metals"));
    assertEquals("deep_reserve", bank.getAsJsonObject("seals").get("unless").getAsString());
  }

  @Test
  void theReserveRollsItsFewBoxesMoreOften() throws IOException {
    VaultPlacements.write(new WorldgenData(new OutputTree(root)));
    final JsonObject reserve =
        JsonParser.parseString(
                Files.readString(root.resolve("heistcraft/vault_type/deep_reserve.json")))
            .getAsJsonObject();
    assertEquals(
        JsonParser.parseString("{\"min\": 8, \"max\": 11}"), reserve.getAsJsonObject("box_rolls"));
  }

  @Test
  void theTreasuryStartsAtAFixedHeight() throws IOException {
    VaultPlacements.write(new WorldgenData(new OutputTree(root)));
    final String text = Files.readString(root.resolve("worldgen/structure/black_treasury.json"));
    assertFalse(text.contains("project_start_to_heightmap"));
    assertEquals(
        40,
        JsonParser.parseString(text)
            .getAsJsonObject()
            .getAsJsonObject("start_height")
            .get("absolute")
            .getAsInt());
  }
}
