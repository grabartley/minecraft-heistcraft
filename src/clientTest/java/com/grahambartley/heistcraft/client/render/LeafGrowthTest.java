package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeafGrowthTest {

  private static List<String> tokens(
      final int cells, final int composed, final List<List<Integer>> panels) {
    return IntStream.range(0, cells)
        .mapToObj(cell -> LeafGrowth.place(cell, cells, composed, panels))
        .map(place -> place.map(LeafGrowth.Place::token).orElse("none"))
        .toList();
  }

  @Test
  @DisplayName("a leaf no larger than its composed size keeps every cell as composed")
  void aLeafNoLargerThanComposedKeepsItsCells() {
    assertEquals(List.of("0", "1", "2"), tokens(3, 5, List.of()));
    assertEquals(List.of("0", "1", "2", "3", "4"), tokens(5, 5, List.of(List.of(2))));
  }

  @Test
  @DisplayName("every extra cell grows at the one seam a leaf has")
  void extraCellsGrowAtTheOnlySeam() {
    assertEquals(
        List.of("0", "1", "g2", "g2", "g2", "2", "3", "4"), tokens(8, 5, List.of(List.of(2))));
  }

  @Test
  @DisplayName("extra cells are dealt to the panels in turn, the first panel first")
  void extraCellsAreDealtToThePanelsInTurn() {
    assertEquals(
        List.of("0", "g1", "1", "2", "3", "g4", "4"),
        tokens(7, 5, List.of(List.of(4), List.of(1))));
    assertEquals(
        List.of("0", "1", "2", "3", "g4", "4"), tokens(6, 5, List.of(List.of(4), List.of(1))));
  }

  @Test
  @DisplayName("within a panel, its extra cells are spread over its seams in turn")
  void extraCellsAreSpreadOverAPanelsSeams() {
    assertEquals(
        List.of("0", "g1", "g1", "1", "2", "3", "g4", "4"), tokens(8, 5, List.of(List.of(1, 4))));
  }

  @Test
  @DisplayName("a leaf that must grow but lists no seam has no piece")
  void aLeafWithNoSeamHasNoPiece() {
    assertEquals(Optional.empty(), LeafGrowth.place(0, 6, 5, List.of()));
  }

  @ParameterizedTest
  @CsvSource({"3, false, 3", "4, true, g4"})
  @DisplayName("a place names its cell, or the seam it grew at")
  void aPlaceNamesItsCellOrSeam(final int index, final boolean grown, final String token) {
    assertEquals(token, new LeafGrowth.Place(index, grown).token());
  }
}
