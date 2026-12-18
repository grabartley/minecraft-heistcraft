package com.grahambartley.heistcraft.leaf;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.registry.DoorStyleResources;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class LeafGridTest {

  private static final Path SHIPPED =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets/heistcraft/door_leaves");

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

  private static LeafGrid parsed(final String json) {
    return LeafGrid.parse("keep_door", JsonParser.parseString(json).getAsJsonObject());
  }

  @Test
  @DisplayName("an index reads into the cells, flaps and growth of each size")
  void anIndexReadsIntoEachSize() {
    final LeafGrid grid =
        parsed(
            "{\"sizes\":{\"1x2\":{\"left\":[\"a\",\"b\"],\"right\":[\"c\",\"d\"],"
                + "\"flap\":{\"left\":[\"p\"],\"right\":[\"q\"]},"
                + "\"grow\":{\"rows\":[[1]],\"columns\":[],"
                + "\"left\":{\"0,g1\":\"x\"},\"right\":{\"0,g1\":\"y\"}}}}}");
    assertEquals(Optional.of("d"), grid.piece(1, 2, 0, 1, LeafGrid.RIGHT));
    assertEquals(Optional.of("p"), grid.flap(1, 2, 0, LeafGrid.LEFT));
    assertEquals(List.of(List.of(1)), grid.sizes().get("1x2").growth().rows());
    assertEquals(Optional.of("x"), grid.piece(1, 3, 0, 1, LeafGrid.LEFT));
  }

  @Test
  @DisplayName("an unhinged index needs only its left pieces")
  void anUnhingedIndexNeedsOnlyItsLeftPieces() {
    final LeafGrid grid = parsed("{\"hinged\":false,\"sizes\":{\"1x2\":{\"left\":[\"a\",\"b\"]}}}");
    assertEquals(Optional.of("b"), grid.piece(1, 2, 0, 1, LeafGrid.LEFT));
    assertEquals(Optional.empty(), grid.piece(1, 2, 0, 1, LeafGrid.RIGHT));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{}",
        "{\"sizes\":{\"2x2\":{\"left\":[\"a\"],\"right\":[\"e\",\"f\",\"g\",\"h\"]}}}",
        "{\"sizes\":{\"2x2\":{\"left\":[\"a\",\"b\",\"c\",\"d\"]}}}",
        "{\"sizes\":{\"big\":{\"left\":[],\"right\":[]}}}",
        "{\"sizes\":{\"1x2\":{\"left\":[\"a\",\"b\"],\"right\":[\"a\",\"b\"],"
            + "\"flap\":{\"left\":[\"p\",\"q\"],\"right\":[\"r\"]}}}}"
      })
  @DisplayName("an index that lacks its sizes or a piece for a cell is refused whole")
  void anIndexThatLacksAPieceIsRefused(final String json) {
    assertThrows(JsonParseException.class, () -> parsed(json));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{\"rows\":[],\"columns\":[[1]],\"left\":{}}",
        "{\"columns\":[[1]],\"left\":{},\"right\":{}}",
        "{\"rows\":[[]],\"columns\":[],\"left\":{},\"right\":{}}"
      })
  @DisplayName("growth that lacks a hinge, an axis or a seam is refused")
  void growthThatLacksAHingeAxisOrSeamIsRefused(final String grow) {
    assertThrows(
        JsonParseException.class,
        () ->
            parsed(
                "{\"sizes\":{\"1x2\":{\"left\":[\"a\",\"b\"],\"right\":[\"a\",\"b\"],"
                    + "\"grow\":"
                    + grow
                    + "}}}"));
  }

  static Stream<Path> shippedIndexes() throws IOException {
    return Files.list(SHIPPED).sorted();
  }

  private static LeafGrid shipped(final String style) throws IOException {
    return LeafGrid.parse(
        style,
        JsonParser.parseString(Files.readString(SHIPPED.resolve(style + ".json")))
            .getAsJsonObject());
  }

  @ParameterizedTest
  @MethodSource("shippedIndexes")
  @DisplayName("every shipped leaf has a piece for every cell up to nine by nine, on each hinge")
  void everyShippedLeafHasAPieceForEveryCellUpToNineByNine(final Path file) throws IOException {
    final String style = file.getFileName().toString().replace(".json", "");
    final LeafGrid grid = shipped(style);
    final int lowest =
        grid.sizes().keySet().stream().mapToInt(key -> LeafGrid.sides(key)[1]).min().orElseThrow();
    for (final String hinge : List.of(LeafGrid.LEFT, LeafGrid.RIGHT)) {
      if (!grid.sizes().get("1x" + lowest).cells().containsKey(hinge)) {
        continue;
      }
      for (int width = 1; width <= 9; width++) {
        for (int height = lowest; height <= 9; height++) {
          for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
              assertTrue(
                  grid.piece(width, height, column, row, hinge).isPresent(),
                  style + " " + width + "x" + height + " " + column + "," + row + " " + hinge);
            }
          }
        }
      }
    }
  }

  @Test
  @DisplayName("a taller Dutch door splits its pieces where the game splits its halves")
  void aTallerDutchDoorSplitsWhereTheGameDoes() throws IOException {
    final LeafGrowth growth = shipped("dutch_door").sizes().get("5x5").growth();
    final int composedSplit = DutchRows.firstUpperRow(5);
    for (int height = 6; height <= 24; height++) {
      for (int row = 0; row < height; row++) {
        final LeafGrowth.Place place =
            LeafGrowth.place(row, height, 5, growth.rows()).orElseThrow();
        final boolean upper =
            place.grown() ? place.index() > composedSplit : place.index() >= composedSplit;
        assertEquals(row >= DutchRows.firstUpperRow(height), upper, height + " high, row " + row);
      }
    }
  }

  @Test
  @DisplayName("a wider pet door draws its flap where the game puts it, whichever way it faces")
  void aWiderPetDoorDrawsItsFlapWhereTheGamePutsIt() throws IOException {
    final LeafGrid grid = shipped("pet_door");
    for (int width = 1; width <= 24; width++) {
      for (final boolean rightward : List.of(true, false)) {
        final int column = FlapColumn.of(width, rightward);
        for (final int height : new int[] {2, 5, 7, 12}) {
          for (final String hinge : List.of(LeafGrid.LEFT, LeafGrid.RIGHT)) {
            assertTrue(
                grid.flap(width, height, column, hinge).isPresent(),
                width + "x" + height + ", rightward " + rightward + ", " + hinge);
          }
        }
      }
    }
  }
}
