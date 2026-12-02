package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BookshelfDoorTest {

  @TempDir Path assets;

  @Test
  @SuppressWarnings("unchecked")
  void writesOnlyOpenLeavesAndMirrorsTheLeftOne() {
    final int written =
        new BookshelfDoor()
            .slice(
                FamilyProjects.project(
                    List.of(
                        FamilyProjects.cube(
                            0, new Object[] {0L, 2L, 64L}, new Object[] {1L, 4L, 66L})),
                    "minecraft:block/oak_planks"),
                assets);
    assertEquals(6, written);
    final Map<String, Object> right =
        FamilyProjects.model(assets, "bookshelf_door_bottom_right_open");
    final Map<String, Object> left =
        FamilyProjects.model(assets, "bookshelf_door_bottom_left_open");
    assertEquals(
        "minecraft:block/bookshelf", ((Map<String, Object>) right.get("textures")).get("particle"));
    assertArrayEquals(new double[] {0, 2}, FamilyProjects.extent(right, 2));
    assertArrayEquals(new double[] {14, 16}, FamilyProjects.extent(left, 2));
    assertTrue(
        FamilyProjects.elements(FamilyProjects.model(assets, "bookshelf_door_top_right_open"))
            .isEmpty());
  }
}
