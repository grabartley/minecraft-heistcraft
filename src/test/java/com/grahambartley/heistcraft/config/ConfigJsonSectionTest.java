package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConfigJsonSectionTest {

  private static final ConfigJsonSection<AdvancementConfig> SECTION =
      new ConfigJsonSection<>(
          "section",
          HeistCraftConfig::advancements,
          HeistCraftConfig::withAdvancements,
          config -> {
            final JsonObject object = new JsonObject();
            object.addProperty("goal", config.goalXp());
            return object;
          },
          object -> new AdvancementConfig(ConfigJson.readInt(object, "goal", 5), 6));

  @Test
  @DisplayName("a section writes itself under its key and reads itself back onto the base")
  void roundTrips() {
    final JsonObject root = new JsonObject();
    SECTION.writeTo(root, HeistCraftConfig.DEFAULT.withAdvancements(new AdvancementConfig(9, 6)));

    assertTrue(root.has("section"));
    assertEquals(9, SECTION.readFrom(root, HeistCraftConfig.DEFAULT).advancements().goalXp());
  }

  @Test
  @DisplayName("a file with no such section gets the reader's fallbacks")
  void aMissingSectionFallsBack() {
    assertEquals(
        5, SECTION.readFrom(new JsonObject(), HeistCraftConfig.DEFAULT).advancements().goalXp());
  }
}
