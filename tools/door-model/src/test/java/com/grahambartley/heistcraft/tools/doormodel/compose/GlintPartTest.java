package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GlintPartTest {

  private final GlintPart part = new GlintPart();

  private List<Map<String, Object>> glint(final String corner, final String rest) {
    return part.cubes(
        Recipes.of("{'part':'glint','corner':'" + corner + "'" + rest + "}"), Recipes.framed(2, 2));
  }

  @Test
  void aFullGroupIsFourThickLongStrokesAndThreeShortOnes() {
    final List<Map<String, Object>> cubes = glint("hinge", "");
    assertEquals(8, PartCubes.named(cubes, DoorMaterials.GLINT_LONG).size());
    assertEquals(3, PartCubes.named(cubes, DoorMaterials.GLINT_SHORT).size());
    assertEquals(
        Recipes.of(
            "{'name':'" + DoorMaterials.GLINT_LONG + "','from':[0.95,17,3],'to':[2.05,20,6]}"),
        cubes.get(0));
  }

  @ParameterizedTest
  @CsvSource({"hinge, 2, 2, 0, 4", "handle, 4, 3, 1, 11", "hinge, 3, 0, 1, 6"})
  void theGroupStaysInsideTheFrameAtEitherCorner(
      final String corner, final int longs, final int shorts, final int thick, final int cubes) {
    final List<Map<String, Object>> made =
        glint(corner, ",'longs':" + longs + ",'shorts':" + shorts + ",'thick':" + thick);
    assertEquals(cubes, made.size());
    for (final Map<String, Object> cube : made) {
      assertTrue(PartCubes.from(cube, 2) >= 2 && PartCubes.to(cube, 2) <= 30);
      assertTrue(PartCubes.from(cube, 1) >= 4 && PartCubes.to(cube, 1) <= 30);
      assertEquals(0.95, PartCubes.from(cube, 0));
      assertEquals(2.05, PartCubes.to(cube, 0));
    }
  }
}
