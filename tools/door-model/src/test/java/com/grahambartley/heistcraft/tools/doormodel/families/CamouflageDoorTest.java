package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CamouflageDoorTest {

  @TempDir Path assets;

  private static Project leaf() {
    return FamilyProjects.project(
        List.of(FamilyProjects.cube(0, new Object[] {0L, 0L, 0L}, new Object[] {3L, 16L, 16L})),
        "minecraft:block/stone");
  }

  @Test
  @SuppressWarnings("unchecked")
  void theLeafCullsEveryFaceButTheOneFacingIntoTheRoom() {
    assertEquals(8, new CamouflageDoor().slice(leaf(), assets));
    final Map<String, Object> model = FamilyProjects.model(assets, "camouflage_door_leaf");
    final Map<String, Object> textures = (Map<String, Object>) model.get("textures");
    assertEquals("particle", textures.keySet().iterator().next());
    assertEquals("minecraft:block/stone", textures.get("t0"));
    final Map<String, Object> faces =
        (Map<String, Object>) FamilyProjects.elements(model).get(0).get("faces");
    assertEquals(6, faces.size());
    faces.forEach(
        (name, f) -> {
          final Map<String, Object> face = (Map<String, Object>) f;
          if (name.equals("east")) {
            assertFalse(face.containsKey("cullface"));
          } else {
            assertEquals(name, face.get("cullface"));
          }
        });
    assertEquals(
        Map.of("parent", "minecraft:block/stone"),
        FamilyProjects.model(assets, "camouflage_door_closed"));
  }

  @ParameterizedTest
  @CsvSource({"bottom,left", "middle,right", "top,left"})
  void everyOpenCellShowsTheLeaf(final String seg, final String hinge) {
    new CamouflageDoor().slice(leaf(), assets);
    assertEquals(
        Map.of("parent", "heistcraft:block/camouflage_door_leaf"),
        FamilyProjects.model(assets, "camouflage_door_" + seg + "_" + hinge + "_open"));
  }

  @Test
  @SuppressWarnings("unchecked")
  void failsWhenTheFirstCubeHasNoTexturedFace() {
    final Project bare = leaf();
    ((Map<String, Object>) bare.elements().get(0).get("faces"))
        .values()
        .forEach(f -> ((Map<String, Object>) f).put("texture", null));
    assertThrows(IllegalStateException.class, () -> new CamouflageDoor().slice(bare, assets));
  }
}
