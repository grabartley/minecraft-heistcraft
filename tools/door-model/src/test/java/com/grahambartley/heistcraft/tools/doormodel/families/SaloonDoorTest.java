package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SaloonDoorTest {

  @TempDir Path assets;

  @Test
  void shiftsTheLeafToTheBlockMiddleAndStandsOnTheBlockParent() {
    final int written =
        new SaloonDoor()
            .slice(
                FamilyProjects.project(
                    List.of(
                        FamilyProjects.cube(
                            0, new Object[] {0L, 2L, 64L}, new Object[] {3L, 4L, 66L}),
                        FamilyProjects.cube(
                            0, new Object[] {0L, 34L, 64L}, new Object[] {3L, 36L, 66L})),
                    "minecraft:block/dark_oak_planks"),
                assets);
    assertEquals(4, written);
    final Map<String, Object> left = FamilyProjects.model(assets, "saloon_door_bottom_left");
    assertEquals("parent", left.keySet().iterator().next());
    assertEquals("minecraft:block/block", left.get("parent"));
    assertArrayEquals(new double[] {6.5, 9.5}, FamilyProjects.extent(left, 0));
    assertArrayEquals(new double[] {0, 2}, FamilyProjects.extent(left, 2));
    final Map<String, Object> right = FamilyProjects.model(assets, "saloon_door_top_right");
    assertArrayEquals(new double[] {14, 16}, FamilyProjects.extent(right, 2));
    assertFalse(Files.exists(assets.resolve("models/block/saloon_door_middle_left.json")));
  }
}
