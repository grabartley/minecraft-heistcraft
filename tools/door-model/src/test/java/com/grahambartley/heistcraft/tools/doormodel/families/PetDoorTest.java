package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PetDoorTest {

  private static final String FACE = "{\"uv\":[0,0,4,4],\"texture\":\"#f\"}";
  private static final String FACES =
      "{\"north\":"
          + FACE
          + ",\"east\":"
          + FACE
          + ",\"south\":"
          + FACE
          + ",\"west\":"
          + FACE
          + ",\"up\":"
          + FACE
          + ",\"down\":"
          + FACE
          + "}";

  @TempDir Path root;

  private Path flapSource() throws IOException {
    final Path file = root.resolve("flap.json");
    final StringBuilder json = new StringBuilder("{\"elements\":[");
    for (int i = 0; i < 4; i++) {
      json.append(i == 0 ? "" : ",")
          .append("{\"from\":[1,4,5],\"to\":[2,8,11],\"faces\":")
          .append(FACES)
          .append('}');
    }
    Files.writeString(file, json.append("]}").toString());
    return file;
  }

  private static Project door() {
    return FamilyProjects.project(
        List.of(
            FamilyProjects.cube(0, new Object[] {0L, 10L, 2L}, new Object[] {3L, 12L, 4L}),
            FamilyProjects.cube(1, new Object[] {0L, 60L, 2L}, new Object[] {3L, 62L, 4L}),
            FamilyProjects.cube(2, new Object[] {0L, 66L, 2L}, new Object[] {3L, 68L, 4L})),
        "minecraft:block/door_part",
        "minecraft:block/gap_part",
        "minecraft:block/flap_relief");
  }

  @Test
  void slicesTheDoorTheFlapCellsAndTheFlapLeaf() throws IOException {
    final Path assets = root.resolve("assets");
    assertEquals(65, new PetDoor(flapSource()).slice(door(), assets));
    assertEquals(
        Set.of("minecraft:block/door_part", "minecraft:block/oak_planks"),
        FamilyProjects.textures(FamilyProjects.model(assets, "pet_door_bottom_first_left")));
    assertEquals(
        Set.of(
            "minecraft:block/flap_relief",
            "minecraft:block/oak_planks",
            "heistcraft:block/pet_door_flap"),
        FamilyProjects.textures(FamilyProjects.model(assets, "pet_door_flap_first_left")));
    assertEquals(
        Map.of("parent", "heistcraft:block/pet_door_flap_last_right"),
        FamilyProjects.model(assets, "pet_door_flap_last_left_open"));
    assertEquals(
        Set.of("heistcraft:block/pet_door_flap"),
        FamilyProjects.textures(FamilyProjects.model(assets, "mechanism/pet_flap")));
  }

  @Test
  void theGapBetweenTheDoorAndTheFlapBandIsLeftOut() throws IOException {
    final Path assets = root.resolve("assets");
    new PetDoor(flapSource()).slice(door(), assets);
    for (final String seg : List.of("bottom", "middle", "top")) {
      for (final String col : List.of("first", "inner", "last", "only")) {
        final Set<Object> textures =
            FamilyProjects.textures(
                FamilyProjects.model(assets, "pet_door_" + seg + "_" + col + "_left"));
        assertFalse(textures.contains("minecraft:block/gap_part"));
      }
    }
  }

  @Test
  void failsWhenTheFlapSourceIsMissing() {
    final PetDoor door = new PetDoor(root.resolve("missing.json"));
    assertThrows(UncheckedIOException.class, () -> door.slice(door(), root.resolve("assets")));
  }
}
