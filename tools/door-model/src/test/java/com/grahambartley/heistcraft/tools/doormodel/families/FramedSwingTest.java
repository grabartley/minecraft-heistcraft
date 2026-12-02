package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FramedSwingTest {

  @TempDir Path assets;

  @ParameterizedTest
  @CsvSource({
    "plain_door,heistcraft:block/plain_door_middle_first,false",
    "barn_door,minecraft:block/mangrove_planks,true"
  })
  @SuppressWarnings("unchecked")
  void writesAFramedPanelWithOnlyItsTwoBroadFaces(
      final String style, final String panel, final boolean turned) {
    final int written =
        FramedSwing.write(
            style,
            FamilyProjects.project(
                List.of(
                    FamilyProjects.cube(0, new Object[] {0L, 2L, 2L}, new Object[] {3L, 4L, 4L})),
                "minecraft:block/iron_block"),
            "bottom",
            "middle",
            "first",
            "cell",
            assets.resolve("models/block"));
    assertEquals(4, written);
    final Map<String, Object> left = FamilyProjects.model(assets, "cell_left");
    assertEquals(panel, ((Map<String, Object>) left.get("textures")).get("panel"));
    assertTrue(FamilyProjects.textures(left).contains("minecraft:block/iron_block"));
    boolean sawPanel = false;
    for (final Map<String, Object> e : FamilyProjects.elements(left)) {
      for (final Map.Entry<String, Object> face :
          ((Map<String, Object>) e.get("faces")).entrySet()) {
        final Map<String, Object> f = (Map<String, Object>) face.getValue();
        if ("#panel".equals(f.get("texture"))) {
          sawPanel = true;
          assertTrue(Set.of("west", "east").contains(face.getKey()));
          assertEquals(turned, f.containsKey("rotation"));
        }
      }
    }
    assertTrue(sawPanel);
    assertEquals(
        Map.of("parent", "heistcraft:block/cell_right"),
        FamilyProjects.model(assets, "cell_left_open"));
    assertEquals(
        Map.of("parent", "heistcraft:block/cell_left"),
        FamilyProjects.model(assets, "cell_right_open"));
    assertFalse(FamilyProjects.model(assets, "cell_right").containsKey("parent"));
  }
}
