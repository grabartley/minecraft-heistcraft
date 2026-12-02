package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BandTest {

  private static Project fiveCubes() {
    return FamilyProjects.project(
        List.of(
            FamilyProjects.cube(0, new Object[] {0L, 0L, 0L}, new Object[] {1L, 2L, 1L}),
            FamilyProjects.cube(0, new Object[] {0L, 63L, 0L}, new Object[] {1L, 65L, 1L}),
            FamilyProjects.cube(0, new Object[] {0L, 64L, 0L}, new Object[] {1L, 66L, 1L}),
            FamilyProjects.cube(0, new Object[] {0L, 70.5, 0L}, new Object[] {1L, 72L, 1L}),
            FamilyProjects.cube(0, new Object[] {0L, 80L, 0L}, new Object[] {1L, 81L, 1L})),
        "minecraft:block/oak_planks");
  }

  @Test
  void keepsCubesWhoseBottomSitsInTheBandAndDropsThemToZero() {
    final Project band = Band.of(fiveCubes(), 64, 16);
    assertEquals(2, band.elements().size());
    assertEquals(List.of(0L, 0L, 0L), band.elements().get(0).get("from"));
    assertEquals(List.of(1L, 2L, 1L), band.elements().get(0).get("to"));
    assertEquals(List.of(0L, 6.5, 0L), band.elements().get(1).get("from"));
    assertEquals(List.of(1L, 8L, 1L), band.elements().get(1).get("to"));
    assertEquals(List.of(0L, 6.5, 0L), band.elements().get(1).get("origin"));
  }

  @Test
  void aTallBandKeepsEverythingBelowItsTop() {
    assertEquals(2, Band.of(fiveCubes(), 0, 64).elements().size());
  }

  @Test
  void leavesTheSourceProjectAsItWasAndSharesItsTextures() {
    final Project source = fiveCubes();
    final Project band = Band.of(source, 64, 16);
    final Map<String, Object> third = source.elements().get(2);
    assertEquals(List.of(0L, 64L, 0L), third.get("from"));
    assertEquals(5, source.elements().size());
    assertSame(source.textures(), band.textures());
  }
}
