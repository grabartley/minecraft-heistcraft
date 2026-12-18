package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ClusterPartTest {

  private final ClusterPart part = new ClusterPart();

  private List<Map<String, Object>> cluster(final String crystals) {
    return part.cubes(
        Recipes.of(
            "{'part':'cluster','material':'c','at':[0.5,0.5],'size':6,'proud':0.3,"
                + "'crystals':"
                + crystals
                + "}"),
        Recipes.framed(1, 2));
  }

  @Test
  void eachCrystalRisesFromOneBaseAtItsShareOfTheSize() {
    final List<Map<String, Object>> cubes = cluster("[[22.5,0.5,-1],[0,1,0],[-22.5,0.5,1]]");
    assertEquals(3, cubes.size());
    final double base = PartCubes.from(cubes.get(1), 1);
    assertEquals(14, base);
    assertEquals(6, PartCubes.to(cubes.get(1), 1) - base);
    assertEquals(3, PartCubes.to(cubes.get(0), 1) - PartCubes.from(cubes.get(0), 1));
    assertFalse(cubes.get(1).containsKey("rotation"));
    assertTrue(cubes.get(0).containsKey("rotation"));
    assertEquals(8.0, (PartCubes.from(cubes.get(1), 2) + PartCubes.to(cubes.get(1), 2)) / 2);
    assertEquals(List.of(1.5, 14L, 8L), cubes.get(0).get("origin"));
  }

  @Test
  void crystalsStandSideBySideByTheirOffset() {
    final List<Map<String, Object>> cubes = cluster("[[0,1,-1],[0,1,1]]");
    assertEquals(PartCubes.to(cubes.get(0), 2), PartCubes.from(cubes.get(1), 2) - 2);
  }

  @ParameterizedTest
  @CsvSource({"30, 1, 0", "0, 0, 0", "0, 1.2, 0", "0, 1, 1.5"})
  void refusesACrystalItCannotDraw(final double angle, final double share, final double offset) {
    assertThrows(
        IllegalArgumentException.class,
        () -> cluster("[[" + angle + "," + share + "," + offset + "]]"));
  }

  @Test
  void crystalsCanChangeWithTheLeaf() {
    assertEquals(2, cluster("{'by':'height','values':[[],[[0,1,0],[0,0.5,1]]]}").size());
  }

  @Test
  void refusesAClusterWithNoCrystalsOrNoPlace() {
    assertThrows(IllegalArgumentException.class, () -> cluster("[]"));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            part.cubes(
                Recipes.of("{'part':'cluster','material':'c','crystals':[[0,1,0]]}"),
                Recipes.framed(1, 2)));
  }
}
