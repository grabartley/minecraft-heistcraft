package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StainedGlassDoorTest {

  @TempDir Path assets;
  private int written;

  @BeforeEach
  void slice() throws IOException {
    final Path models = Files.createDirectories(assets.resolve("models/block"));
    Files.writeString(models.resolve("stained_glass_door_stale.json"), "{}");
    Files.writeString(models.resolve("oak_door_bottom.json"), "{}");
    Files.createDirectories(assets.resolve("blockstates"));
    Files.writeString(
        assets.resolve("blockstates/stained_glass_door.json"),
        "{\"variants\":{\"segment=bottom\":{\"model\":\"heistcraft:block/x_bottom_left\"}}}");
    written =
        new StainedGlassDoor()
            .slice(
                FamilyProjects.project(
                    List.of(
                        FamilyProjects.cube(
                            0, new Object[] {0L, 2L, 2L}, new Object[] {3L, 3L, 6L}),
                        FamilyProjects.cube(
                            1, new Object[] {0L, 8L, 8L}, new Object[] {1L, 10L, 10L})),
                    "heistcraft:block/stained_glass_door_lead",
                    "minecraft:block/glass"),
                assets);
  }

  @Test
  @SuppressWarnings("unchecked")
  void theLeadModelLeavesTheGlassToItsChildren() {
    assertEquals(12 * (2 + 17 * 4), written);
    final Map<String, Object> lead =
        FamilyProjects.model(assets, "stained_glass_door_lead_bottom_first_left");
    final Map<String, Object> textures = (Map<String, Object>) lead.get("textures");
    assertEquals("#glass", textures.get("particle"));
    assertFalse(textures.containsValue("minecraft:block/glass"));
    assertTrue(textures.containsValue("heistcraft:block/stained_glass_door_lead"));
    assertTrue(
        FamilyProjects.elements(lead).stream()
            .anyMatch(
                e ->
                    ((List<Object>) e.get("from")).get(0).equals(1L)
                        && ((List<Object>) e.get("to")).get(0).equals(2L)));
    boolean glassFace = false;
    for (final Map<String, Object> e : FamilyProjects.elements(lead)) {
      for (final Object f : ((Map<String, Object>) e.get("faces")).values()) {
        glassFace |= "#glass".equals(((Map<String, Object>) f).get("texture"));
      }
    }
    assertTrue(glassFace);
  }

  @ParameterizedTest
  @CsvSource({
    "red,left,left,minecraft:block/red_stained_glass",
    "red,left_open,right,minecraft:block/red_stained_glass",
    "undyed,right,right,minecraft:block/glass",
    "black,right_open,left,minecraft:block/black_stained_glass"
  })
  void eachDyeIsAChildOfTheMatchingLead(
      final String dye, final String pose, final String lead, final String glass) {
    assertEquals(
        Map.of(
            "parent",
            "heistcraft:block/stained_glass_door_lead_middle_inner_" + lead,
            "textures",
            Map.of("glass", glass)),
        FamilyProjects.model(assets, "stained_glass_door_" + dye + "_middle_inner_" + pose));
  }

  @Test
  void clearsItsOldModelsOnlyAndAddsColumnsToTheBlockstate() throws IOException {
    assertFalse(Files.exists(assets.resolve("models/block/stained_glass_door_stale.json")));
    assertTrue(Files.exists(assets.resolve("models/block/oak_door_bottom.json")));
    assertTrue(
        Files.readString(assets.resolve("blockstates/stained_glass_door.json"))
            .contains("x_bottom_last_left"));
  }

  @ParameterizedTest
  @CsvSource({
    "undyed,minecraft:block/glass",
    "light_blue,minecraft:block/light_blue_stained_glass"
  })
  void glassOfNamesTheVanillaGlass(final String dye, final String glass) {
    assertEquals(glass, StainedGlassDoor.glassOf(dye));
  }
}
