package com.grahambartley.heistcraft.tools.structures.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WorldgenDataTest {

  @TempDir Path root;

  @Test
  void aStructureEndsWithANewlineAndAppendsItsExtras() throws IOException {
    new WorldgenData(new OutputTree(root))
        .structure(
            "s",
            "vault",
            "tag",
            "vault/s/head",
            "surface_structures",
            "none",
            3,
            64,
            -2,
            "WORLD_SURFACE_WG",
            Json.object("cover", 3));
    final String text = Files.readString(root.resolve("worldgen/structure/s.json"));
    assertTrue(text.endsWith("}\n"));
    final JsonObject json = JsonParser.parseString(text).getAsJsonObject();
    assertEquals("#heistcraft:has_structure/tag", json.get("biomes").getAsString());
    assertEquals(-2, json.getAsJsonObject("start_height").get("absolute").getAsInt());
    assertEquals(
        List.of(
            "type",
            "vault",
            "biomes",
            "step",
            "spawn_overrides",
            "terrain_adaptation",
            "start_pool",
            "size",
            "start_height",
            "max_distance_from_center",
            "use_expansion_hack",
            "liquid_settings",
            "project_start_to_heightmap",
            "cover"),
        List.copyOf(json.keySet()));
  }

  @Test
  void aStructureWithoutAHeightmapLeavesItOut() throws IOException {
    new WorldgenData(new OutputTree(root))
        .structure("s", "v", "t", "p", "step", "none", 1, 1, 0, null, Json.object());
    assertTrue(!Files.readString(root.resolve("worldgen/structure/s.json")).contains("heightmap"));
  }

  @Test
  void aSpreadWritesTheSetAndItsTag() throws IOException {
    new WorldgenData(new OutputTree(root)).spread("v", "v", List.of("v_a", "v_b"), 10, 4, 99);
    final JsonObject set =
        JsonParser.parseString(Files.readString(root.resolve("worldgen/structure_set/v.json")))
            .getAsJsonObject();
    assertEquals(99, set.getAsJsonObject("placement").get("salt").getAsInt());
    final JsonObject tag =
        JsonParser.parseString(Files.readString(root.resolve("tags/worldgen/structure/v.json")))
            .getAsJsonObject();
    assertEquals(2, tag.getAsJsonArray("values").size());
  }

  @Test
  void biomesAndProcessorsWriteUnderTheirFolders() {
    final WorldgenData data = new WorldgenData(new OutputTree(root));
    data.biomes("b", "minecraft:plains", WorldgenData.optional("#c:is_plains"));
    data.processors("p", new WorldgenData.Rule("stone", "cobblestone", .5));
    assertTrue(Files.exists(root.resolve("tags/worldgen/biome/has_structure/b.json")));
    assertTrue(Files.exists(root.resolve("worldgen/processor_list/vault/p.json")));
  }

  @Test
  void townsAreVillagesAndOutposts() {
    assertEquals(
        List.of(
            Json.object("other_set", "minecraft:villages", "chunk_count", 10),
            Json.object("other_set", "minecraft:pillager_outposts", "chunk_count", 8)),
        WorldgenData.towns());
  }
}
