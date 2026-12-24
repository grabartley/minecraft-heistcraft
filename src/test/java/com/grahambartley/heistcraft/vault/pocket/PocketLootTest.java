package com.grahambartley.heistcraft.vault.pocket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PocketLootTest {

  private static final Path FILE =
      Path.of("src/main/resources/data/heistcraft/loot_table/gameplay/pickpocket.json");
  private static final UUID GUARD = new UUID(1L, 1L);
  private static final UUID THIEF = new UUID(2L, 2L);

  private static JsonArray entries() throws IOException {
    final JsonArray pools =
        JsonParser.parseString(Files.readString(FILE)).getAsJsonObject().getAsJsonArray("pools");
    assertEquals(1, pools.size());
    assertEquals(1, pools.get(0).getAsJsonObject().get("rolls").getAsInt());
    return pools.get(0).getAsJsonObject().getAsJsonArray("entries");
  }

  @Test
  @DisplayName("the table gives emeralds 60, gold nuggets 25, a lockpick 10 and a gold lock 5")
  void weights() throws IOException {
    final Map<String, Integer> weights = new LinkedHashMap<>();
    for (final var entry : entries()) {
      final JsonObject row = entry.getAsJsonObject();
      weights.put(row.get("name").getAsString(), row.get("weight").getAsInt());
    }
    assertEquals(
        Map.of(
            "minecraft:emerald", 60,
            "minecraft:gold_nugget", 25,
            "heistcraft:lockpick", 10,
            "heistcraft:gold_lock", 5),
        weights);
  }

  @Test
  @DisplayName("the table gives 1 to 3 emeralds or 4 to 8 nuggets")
  void counts() throws IOException {
    assertCount(entries().get(0).getAsJsonObject(), 1, 3);
    assertCount(entries().get(1).getAsJsonObject(), 4, 8);
  }

  @Test
  @DisplayName("lifted emeralds are stolen ones")
  void emeraldsAreStolen() throws IOException {
    final JsonObject marked =
        entries().get(0).getAsJsonObject().getAsJsonArray("functions").get(1).getAsJsonObject();
    assertTrue(marked.getAsJsonObject("components").has("heistcraft:stolen"));
  }

  @Test
  @DisplayName("the roll is set by the site, the run, the guard and the thief")
  void seed() {
    final long seed = PocketLoot.seed(4L, 2, GUARD, THIEF);
    assertEquals(seed, PocketLoot.seed(4L, 2, GUARD, THIEF));
    assertNotEquals(seed, PocketLoot.seed(5L, 2, GUARD, THIEF));
    assertNotEquals(seed, PocketLoot.seed(4L, 3, GUARD, THIEF));
    assertNotEquals(seed, PocketLoot.seed(4L, 2, THIEF, THIEF));
    assertNotEquals(seed, PocketLoot.seed(4L, 2, GUARD, GUARD));
  }

  private static void assertCount(final JsonObject entry, final int min, final int max) {
    final JsonObject count =
        entry.getAsJsonArray("functions").get(0).getAsJsonObject().getAsJsonObject("count");
    assertEquals(min, count.get("min").getAsInt());
    assertEquals(max, count.get("max").getAsInt());
  }
}
