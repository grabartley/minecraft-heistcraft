package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DutchDoorTest {

  @TempDir Path assets;
  private int written;

  @BeforeEach
  void sliceOneCubePerBand() {
    final List<Map<String, Object>> cubes = new ArrayList<>();
    final String[] textures = new String[7];
    for (int k = 0; k < 7; k++) {
      final long y = k * 64L + 2;
      cubes.add(FamilyProjects.cube(k, new Object[] {0L, y, 2L}, new Object[] {3L, y + 4, 6L}));
      textures[k] = "minecraft:block/band_" + k;
    }
    written = new DutchDoor().slice(FamilyProjects.project(cubes, textures), assets);
  }

  @ParameterizedTest
  @CsvSource({
    "0,bottom_none",
    "1,bottom_below",
    "2,middle_none",
    "3,middle_below",
    "4,middle_above",
    "5,top_none",
    "6,top_above"
  })
  void eachRowHoldsOnlyItsOwnBandAndTheOakPanel(final int band, final String row) {
    assertEquals(112, written);
    assertEquals(
        Set.of("minecraft:block/band_" + band, "minecraft:block/oak_planks"),
        FamilyProjects.textures(FamilyProjects.model(assets, "dutch_door_" + row + "_first_left")));
    assertEquals(
        Set.of("minecraft:block/oak_planks"),
        FamilyProjects.textures(FamilyProjects.model(assets, "dutch_door_" + row + "_inner_left")));
    assertEquals(
        Map.of("parent", "heistcraft:block/dutch_door_" + row + "_last_right"),
        FamilyProjects.model(assets, "dutch_door_" + row + "_last_left_open"));
  }
}
