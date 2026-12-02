package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PanelDoorFamilyTest {

  @TempDir Path assets;

  @SuppressWarnings("unchecked")
  private static boolean hasDownFace(final Map<String, Object> model) {
    return FamilyProjects.elements(model).stream()
        .anyMatch(e -> ((Map<String, Object>) e.get("faces")).containsKey("down"));
  }

  @Test
  void slicesAlongTheLeafWithOneModelPerCell() {
    final int written =
        new PanelDoorFamily("test_door", 0)
            .slice(
                FamilyProjects.project(
                    List.of(
                        FamilyProjects.cube(
                            0, new Object[] {2L, 34L, 6L}, new Object[] {4L, 36L, 10L})),
                    "minecraft:block/oak_planks"),
                assets);
    assertEquals(12, written);
    assertTrue(Files.exists(assets.resolve("models/block/test_door_top_first.json")));
    assertFalse(Files.exists(assets.resolve("models/block/test_door_top_first_left.json")));
    assertTrue(hasDownFace(FamilyProjects.model(assets, "test_door_top_first")));
  }

  @Test
  void aHeadTakesTheDownFaceOffTopRowCubesBelowTheCutLine() {
    new PanelDoorFamily("test_door", 0.25)
        .slice(
            FamilyProjects.project(
                List.of(
                    FamilyProjects.cube(
                        0, new Object[] {2L, 34L, 6L}, new Object[] {4L, 36L, 10L})),
                "minecraft:block/oak_planks"),
            assets);
    assertFalse(hasDownFace(FamilyProjects.model(assets, "test_door_top_first")));
  }
}
