package com.grahambartley.heistcraft.leaf;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class LeafGridTest {

  private static final LeafGrid GRID =
      LeafGrid.of(
          Map.of(
              "1x2",
              new LeafGrid.Size(
                  Map.of("left", List.of("a0", "a1"), "right", List.of("b0", "b1")),
                  Map.of("left", List.of("f0")),
                  LeafGrowth.NONE,
                  Map.of()),
              "2x2",
              new LeafGrid.Size(
                  Map.of("left", List.of("c0", "c1", "c2", "c3")),
                  Map.of("left", List.of("f0", "f1")),
                  new LeafGrowth(List.of(List.of(1)), List.of(List.of(1))),
                  Map.of(
                      "left",
                      Map.of(
                          "0,g1", "r0",
                          "1,g1", "r1",
                          "g1,0", "k0",
                          "g1,1", "k1",
                          "g1,g1", "kr")))));

  @Test
  @DisplayName("the widest and tallest sizes are read from the size keys")
  void readsTheLargestSides() {
    assertEquals(2, GRID.widest());
    assertEquals(2, GRID.tallest());
  }

  @Test
  @DisplayName("a size key is width by height")
  void readsSides() {
    assertArrayEquals(new int[] {3, 5}, LeafGrid.sides("3x5"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"3", "3x", "x5", "3x5x1", "ax5"})
  @DisplayName("a malformed size key is refused by name")
  void refusesAMalformedSize(final String size) {
    final IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> LeafGrid.sides(size));
    assertEquals("A leaf size is width x height, not " + size, error.getMessage());
  }

  @ParameterizedTest
  @CsvSource({
    "1,2,0,0,left,a0",
    "1,2,0,1,right,b1",
    "2,2,1,0,left,c1",
    "2,2,1,1,left,c3",
    "2,3,0,1,left,r0",
    "2,3,1,2,left,c3",
    "3,2,1,0,left,k0",
    "3,3,1,1,left,kr",
    "3,3,2,2,left,c3"
  })
  @DisplayName("a cell reads its composed piece, or its grown piece past the largest size")
  void findsThePiece(
      final int width,
      final int height,
      final int column,
      final int row,
      final String hinge,
      final String piece) {
    assertEquals(Optional.of(piece), GRID.piece(width, height, column, row, hinge));
  }

  @ParameterizedTest
  @CsvSource({"1,2,1,0,left", "1,2,0,2,left", "1,2,-1,0,left", "2,2,0,0,right", "1,1,0,0,left"})
  @DisplayName("a cell outside the leaf, a missing hinge or a missing size has no piece")
  void hasNoPiece(
      final int width, final int height, final int column, final int row, final String hinge) {
    assertEquals(Optional.empty(), GRID.piece(width, height, column, row, hinge));
  }

  @ParameterizedTest
  @CsvSource({"1,2,0,f0", "2,2,1,f1", "2,7,1,f1", "3,2,0,f0", "3,2,2,f1"})
  @DisplayName("a flap reads its column's piece at any height")
  void findsTheFlap(final int width, final int height, final int column, final String piece) {
    assertEquals(Optional.of(piece), GRID.flap(width, height, column, "left"));
  }

  @Test
  @DisplayName("a grown column has no flap, so the flap stays one piece")
  void aGrownColumnHasNoFlap() {
    assertEquals(Optional.empty(), GRID.flap(3, 2, 1, "left"));
    assertEquals(Optional.empty(), GRID.flap(2, 2, 2, "left"));
    assertEquals(Optional.empty(), GRID.flap(1, 2, 0, "right"));
  }

  @Test
  @DisplayName("every piece name is listed once, sorted")
  void listsEveryName() {
    assertEquals(
        List.of(
            "a0", "a1", "b0", "b1", "c0", "c1", "c2", "c3", "f0", "f1", "k0", "k1", "kr", "r0",
            "r1"),
        GRID.names().toList());
  }
}
