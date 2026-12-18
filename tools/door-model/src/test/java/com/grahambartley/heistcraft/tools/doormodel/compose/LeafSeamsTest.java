package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeafSeamsTest {

  private static final Span DEPTH = new Span(0, 3);
  private static final Span WHOLE = new Span(0, 80);
  private static final Map<String, Object> SLAB = up(0, 80);

  private static Map<String, Object> up(final double from, final double to) {
    return Cubes.cube("m", DEPTH, new Span(from, to), WHOLE);
  }

  @Test
  void aSeamCrossedOnlyByLongCubesIsClean() {
    assertTrue(LeafSeams.clean(List.of(SLAB, up(20, 40)), 32, LeafSeams.UP));
  }

  @Test
  void aSeamCrossedByAPointPartIsNot() {
    assertFalse(LeafSeams.clean(List.of(SLAB, LeafSeams.fixed(up(20, 40))), 32, LeafSeams.UP));
  }

  @Test
  void aSeamCrossedByACubeNoLongerThanHalfACellIsNot() {
    assertFalse(LeafSeams.clean(List.of(SLAB, up(28, 36)), 32, LeafSeams.UP));
    assertTrue(LeafSeams.clean(List.of(SLAB, up(28, 36.5)), 32, LeafSeams.UP));
  }

  @Test
  void aSeamCrossedByATurnedCubeIsNot() {
    assertFalse(LeafSeams.clean(List.of(Cubes.turned(up(20, 40), 45)), 32, LeafSeams.UP));
  }

  @Test
  void aPointPartThatOnlyMeetsTheSeamLeavesItClean() {
    assertTrue(LeafSeams.clean(List.of(SLAB, LeafSeams.fixed(up(32, 36))), 32, LeafSeams.UP));
  }

  @Test
  void eachPanelListsItsCleanSeamsAndNoSeamInADividerCounts() {
    final LeafSeams.Axis axis =
        LeafSeams.axis(
            List.of(SLAB), List.of(new Span(2, 46), new Span(50, 78)), LeafSeams.UP, 5, Set.of());
    assertEquals(List.of(List.of(1, 2), List.of(4)), axis.seams());
    assertFalse(axis.repeats());
    assertEquals(List.of(1, 2, 4), axis.all());
  }

  @Test
  void aHeldSeamIsNeverGrown() {
    assertEquals(
        List.of(List.of(1, 4)),
        LeafSeams.axis(List.of(SLAB), List.of(new Span(2, 78)), LeafSeams.UP, 5, Set.of(2, 3))
            .seams());
  }

  @Test
  void anAxisWithNoCleanSeamRepeatsTheCellNearestTheMiddleThatTiles() {
    final List<Map<String, Object>> cubes =
        List.of(
            SLAB,
            up(15, 17),
            up(31, 33),
            up(47, 49),
            up(63, 65),
            LeafSeams.fixed(up(20, 24)),
            LeafSeams.fixed(up(36, 40)));
    final LeafSeams.Axis axis =
        LeafSeams.axis(cubes, List.of(new Span(2, 78)), LeafSeams.UP, 5, Set.of());
    assertTrue(axis.repeats());
    assertEquals(List.of(List.of(4)), axis.seams());
    assertEquals(3, axis.cell(4));
  }

  @Test
  void pointPartsThatTouchAreOneFeatureAndNoSeamSplitsIt() {
    final List<Map<String, Object>> cubes =
        List.of(SLAB, LeafSeams.fixed(up(24, 32)), LeafSeams.fixed(up(32, 40)));
    assertEquals(List.of(new Span(24, 40)), LeafSeams.features(cubes, LeafSeams.UP));
    assertFalse(LeafSeams.clean(cubes, 32, LeafSeams.UP));
  }

  @Test
  void pointPartsApartAreSeparateFeatures() {
    assertEquals(
        List.of(new Span(20, 24), new Span(40, 44)),
        LeafSeams.features(
            List.of(SLAB, LeafSeams.fixed(up(20, 24)), LeafSeams.fixed(up(40, 44))), LeafSeams.UP));
  }

  @Test
  void aSeamBetweenTwoShortPiecesOfARunIsNotClean() {
    final List<Map<String, Object>> cubes =
        List.of(SLAB, LeafSeams.run(up(26, 30)), LeafSeams.run(up(34, 38)));
    assertTrue(LeafSeams.inRun(cubes, 32, LeafSeams.UP));
    assertFalse(LeafSeams.clean(cubes, 32, LeafSeams.UP));
  }

  @Test
  void aRunOnOneSideOfASeamOrOfLongPiecesLeavesItClean() {
    assertFalse(LeafSeams.inRun(List.of(SLAB, LeafSeams.run(up(26, 30))), 32, LeafSeams.UP));
    assertFalse(
        LeafSeams.inRun(
            List.of(SLAB, LeafSeams.run(up(10, 30)), LeafSeams.run(up(34, 38))), 32, LeafSeams.UP));
    assertFalse(LeafSeams.inRun(List.of(SLAB, up(26, 30), up(34, 38)), 32, LeafSeams.UP));
  }

  @Test
  void aRunCubeIsMarkedAndKeepsEverythingElse() {
    final Map<String, Object> run = LeafSeams.run(up(26, 30));
    assertEquals(true, run.get(LeafSeams.RUN));
    run.remove(LeafSeams.RUN);
    assertEquals(up(26, 30), run);
  }

  @Test
  void aCellTilesWhenWhatIsCutAtItsFootMatchesWhatIsCutAtItsHead() {
    final List<Map<String, Object>> cubes = List.of(SLAB, up(47, 49), up(63, 65));
    assertTrue(LeafSeams.tiles(cubes, 3, LeafSeams.UP));
    assertFalse(LeafSeams.tiles(List.of(SLAB, up(47, 49), up(63, 66)), 3, LeafSeams.UP));
  }

  @Test
  void aCellHoldingAPointPartNeverTiles() {
    assertFalse(LeafSeams.tiles(List.of(SLAB, LeafSeams.fixed(up(52, 56))), 3, LeafSeams.UP));
  }

  @Test
  void anAxisWithNoCleanSeamAndNoCellThatTilesIsRefused() {
    final IllegalStateException error =
        assertThrows(
            IllegalStateException.class,
            () ->
                LeafSeams.axis(
                    List.of(SLAB, LeafSeams.fixed(up(10, 70))),
                    List.of(new Span(2, 78)),
                    LeafSeams.UP,
                    5,
                    Set.of()));
    assertTrue(error.getMessage().contains("5 cells"), error.getMessage());
  }

  @ParameterizedTest
  @CsvSource({"false, 2, 2", "true, 2, 1"})
  void aSeamStandsForTheCellItGrowsOrRepeats(
      final boolean repeats, final int seam, final int cell) {
    assertEquals(cell, new LeafSeams.Axis(List.of(List.of(seam)), repeats).cell(seam));
  }

  @Test
  void aLeafGrowsTallerOnlyAtTheTallestAndWiderOnlyAtTheWidest() {
    final LeafSeams tallest = LeafSeams.of(List.of(SLAB), Recipes.framed(3, 5), Set.of());
    assertEquals(List.of(List.of(1, 2, 3, 4)), tallest.rows().seams());
    assertEquals(LeafSeams.Axis.NONE, tallest.columns());
    final LeafSeams widest = LeafSeams.of(List.of(SLAB), Recipes.framed(5, 3), Set.of());
    assertEquals(LeafSeams.Axis.NONE, widest.rows());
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
        LeafSeams.of(List.of(SLAB), layout, Set.of()).rows().seams());
  }

  @Test
  void stretchingLeavesCubesBelowTheSeamLengthensCubesAcrossItAndMovesCubesAboveIt() {
    final Map<String, Object> turned = Cubes.turned(up(40, 44), 45);
    final List<Map<String, Object>> grown =
        LeafSeams.stretched(List.of(up(0, 16), up(10, 40), turned), LeafSeams.UP, 2);
    assertEquals(0, PartCubes.from(grown.get(0), LeafSeams.UP));
    assertEquals(16, PartCubes.to(grown.get(0), LeafSeams.UP));
    assertEquals(10, PartCubes.from(grown.get(1), LeafSeams.UP));
    assertEquals(56, PartCubes.to(grown.get(1), LeafSeams.UP));
    assertEquals(56, PartCubes.from(grown.get(2), LeafSeams.UP));
    assertEquals(60, PartCubes.to(grown.get(2), LeafSeams.UP));
    assertEquals(
        58, ((Number) ((List<?>) grown.get(2).get("origin")).get(LeafSeams.UP)).doubleValue());
  }
}
