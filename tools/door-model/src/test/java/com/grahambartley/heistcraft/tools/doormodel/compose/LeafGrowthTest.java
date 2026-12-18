package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeafGrowthTest {

  private static final Span DEPTH = new Span(0, 3);
  private static final Span WHOLE = new Span(0, 80);
  private static final Map<String, Object> SLAB = up(0, 80);

  private static Map<String, Object> up(final double from, final double to) {
    return Cubes.cube("m", DEPTH, new Span(from, to), WHOLE);
  }

  @Test
  void aSeamCrossedOnlyByLongCubesIsClean() {
    assertTrue(LeafGrowth.clean(List.of(SLAB, up(20, 40)), 32, LeafGrowth.UP));
  }

  @Test
  void aSeamCrossedByAPointPartIsNot() {
    assertFalse(LeafGrowth.clean(List.of(SLAB, LeafGrowth.fixed(up(20, 40))), 32, LeafGrowth.UP));
  }

  @Test
  void aSeamCrossedByACubeShorterThanHalfACellIsNot() {
    assertFalse(LeafGrowth.clean(List.of(SLAB, up(30, 37)), 32, LeafGrowth.UP));
  }

  @Test
  void aSeamCrossedByATurnedCubeIsNot() {
    assertFalse(LeafGrowth.clean(List.of(Cubes.turned(up(20, 40), 45)), 32, LeafGrowth.UP));
  }

  @Test
  void aPointPartThatOnlyMeetsTheSeamLeavesItClean() {
    assertTrue(LeafGrowth.clean(List.of(SLAB, LeafGrowth.fixed(up(32, 36))), 32, LeafGrowth.UP));
  }

  @Test
  void eachPanelListsItsCleanSeamsAndNoSeamInADividerCounts() {
    final LeafGrowth.Axis axis =
        LeafGrowth.axis(
            List.of(SLAB), List.of(new Span(2, 46), new Span(50, 78)), LeafGrowth.UP, 5, Set.of());
    assertEquals(List.of(List.of(1, 2), List.of(4)), axis.seams());
    assertFalse(axis.repeats());
    assertEquals(List.of(1, 2, 4), axis.all());
  }

  @Test
  void aHeldSeamIsNeverGrown() {
    assertEquals(
        List.of(List.of(1, 4)),
        LeafGrowth.axis(List.of(SLAB), List.of(new Span(2, 78)), LeafGrowth.UP, 5, Set.of(2, 3))
            .seams());
  }

  @Test
  void anAxisWithNoCleanSeamRepeatsTheInnerCellWithFewestPointPartsNearestTheMiddle() {
    final List<Map<String, Object>> cubes =
        List.of(
            SLAB,
            up(15, 17),
            up(31, 33),
            up(47, 49),
            up(63, 65),
            LeafGrowth.fixed(up(20, 24)),
            LeafGrowth.fixed(up(36, 40)));
    final LeafGrowth.Axis axis =
        LeafGrowth.axis(cubes, List.of(new Span(2, 78)), LeafGrowth.UP, 5, Set.of());
    assertTrue(axis.repeats());
    assertEquals(List.of(List.of(4)), axis.seams());
    assertEquals(3, axis.cell(4));
  }

  @ParameterizedTest
  @CsvSource({"false, 2, 2", "true, 2, 1"})
  void aSeamStandsForTheCellItGrowsOrRepeats(
      final boolean repeats, final int seam, final int cell) {
    assertEquals(cell, new LeafGrowth.Axis(List.of(List.of(seam)), repeats).cell(seam));
  }

  @Test
  void aLeafGrowsTallerOnlyAtTheTallestAndWiderOnlyAtTheWidest() {
    final LeafGrowth tallest = LeafGrowth.of(List.of(SLAB), Recipes.framed(3, 5), Set.of());
    assertEquals(List.of(List.of(1, 2, 3, 4)), tallest.rows().seams());
    assertEquals(LeafGrowth.Axis.NONE, tallest.columns());
    final LeafGrowth widest = LeafGrowth.of(List.of(SLAB), Recipes.framed(5, 3), Set.of());
    assertEquals(LeafGrowth.Axis.NONE, widest.rows());
    assertEquals(List.of(List.of(1, 2, 3, 4)), widest.columns().seams());
  }

  @Test
  void rowPanelsAreListedTopFirst() {
    final LeafLayout layout =
        LeafLayout.of(
            Recipes.of("{'stile':2,'topRail':2,'bottomRail':2,'rails':{'at':[48],'thickness':4}}"),
            new LeafSize(5, 5));
    assertEquals(
        List.of(List.of(4), List.of(1, 2)),
        LeafGrowth.of(List.of(SLAB), layout, Set.of()).rows().seams());
  }

  @Test
  void stretchingLeavesCubesBelowTheSeamLengthensCubesAcrossItAndMovesCubesAboveIt() {
    final Map<String, Object> turned = Cubes.turned(up(40, 44), 45);
    final List<Map<String, Object>> grown =
        LeafGrowth.stretched(List.of(up(0, 16), up(10, 40), turned), LeafGrowth.UP, 2);
    assertEquals(0, PartCubes.from(grown.get(0), LeafGrowth.UP));
    assertEquals(16, PartCubes.to(grown.get(0), LeafGrowth.UP));
    assertEquals(10, PartCubes.from(grown.get(1), LeafGrowth.UP));
    assertEquals(56, PartCubes.to(grown.get(1), LeafGrowth.UP));
    assertEquals(56, PartCubes.from(grown.get(2), LeafGrowth.UP));
    assertEquals(60, PartCubes.to(grown.get(2), LeafGrowth.UP));
    assertEquals(
        58, ((Number) ((List<?>) grown.get(2).get("origin")).get(LeafGrowth.UP)).doubleValue());
  }
}
