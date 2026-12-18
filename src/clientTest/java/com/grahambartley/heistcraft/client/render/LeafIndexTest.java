package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.dye.DoorDye;
import com.grahambartley.heistcraft.leaf.LeafGrid;
import com.grahambartley.heistcraft.leaf.LeafGrowth;
import com.grahambartley.heistcraft.pet.PetFlapColumn;
import com.grahambartley.heistcraft.registry.VanillaMaterialTexturesTest;
import com.grahambartley.heistcraft.structure.DutchDoorParts;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class LeafIndexTest {

  private static final JsonObject JSON =
      JsonParser.parseString(
              "{\"sizes\":{\"2x2\":{\"left\":[\"a\",\"b\",\"c\",\"a\"],"
                  + "\"right\":[\"e\",\"f\",\"g\",\"h\"]}}}")
          .getAsJsonObject();
  private static final LeafIndex INDEX = LeafIndex.parse("keep_door", JSON);
  private static final LeafIndex FLAPPED =
      LeafIndex.parse(
          "pet_door",
          JsonParser.parseString(
                  "{\"sizes\":{\"2x2\":{\"left\":[\"a\",\"b\",\"c\",\"d\"],"
                      + "\"right\":[\"e\",\"f\",\"g\",\"h\"],"
                      + "\"flap\":{\"left\":[\"p\",\"q\"],\"right\":[\"r\",\"a\"]}}}}")
              .getAsJsonObject());

  private static final LeafIndex GROWN =
      LeafIndex.parse(
          "pet_door",
          JsonParser.parseString(
                  "{\"sizes\":{\"3x2\":{\"left\":[\"a\",\"b\",\"c\",\"d\",\"e\",\"f\"],"
                      + "\"right\":[\"a\",\"b\",\"c\",\"d\",\"e\",\"f\"],"
                      + "\"flap\":{\"left\":[\"p\",\"q\",\"r\"],\"right\":[\"p\",\"q\",\"r\"]},"
                      + "\"grow\":{\"rows\":[],\"columns\":[[1]],"
                      + "\"left\":{\"g1,0\":\"x\",\"g1,1\":\"y\"},"
                      + "\"right\":{\"g1,0\":\"z\",\"g1,1\":\"y\"}}}}}")
              .getAsJsonObject());

  @ParameterizedTest
  @CsvSource({
    "0, 0, LEFT, a",
    "1, 0, LEFT, b",
    "0, 1, LEFT, c",
    "1, 1, LEFT, a",
    "0, 0, RIGHT, e",
    "1, 1, RIGHT, h"
  })
  @DisplayName("a cell of a leaf gets the piece the index names for its hinge")
  void aCellGetsThePieceTheIndexNames(
      final int column, final int row, final DoorHinge hinge, final String piece) {
    assertEquals(
        Optional.of(Identifier.of("heistcraft", "block/leaf/keep_door/" + piece)),
        INDEX.piece(2, 2, column, row, hinge, DoorDye.UNDYED));
  }

  private static final String DYES =
      Arrays.stream(DoorDye.values())
          .filter(dye -> dye != DoorDye.UNDYED)
          .map(dye -> "\"" + dye.asString() + "\"")
          .toList()
          .toString();
  private static final LeafIndex DYED =
      LeafIndex.parse(
          "stained_glass_door",
          JsonParser.parseString(
                  "{\"sizes\":{\"1x2\":{\"left\":[\"a\",\"b\"],\"right\":[\"c\",\"a\"]}},"
                      + "\"dyes\":"
                      + DYES
                      + "}")
              .getAsJsonObject());

  @ParameterizedTest
  @CsvSource({"UNDYED, a", "RED, red/a", "LIGHT_BLUE, light_blue/a"})
  @DisplayName("a dyed leaf draws the piece recoloured for the dye of its door")
  void aDyedLeafDrawsThePieceForItsDye(final DoorDye dye, final String piece) {
    assertEquals(
        Optional.of(Identifier.of("heistcraft", "block/leaf/stained_glass_door/" + piece)),
        DYED.piece(1, 2, 0, 0, DoorHinge.LEFT, dye));
  }

  @Test
  @DisplayName("a leaf with no dyes draws the same piece whatever the dye")
  void aLeafWithNoDyesIgnoresTheDye() {
    assertEquals(
        INDEX.piece(2, 2, 0, 0, DoorHinge.LEFT, DoorDye.UNDYED),
        INDEX.piece(2, 2, 0, 0, DoorHinge.LEFT, DoorDye.RED));
  }

  @Test
  @DisplayName("a dyed leaf lists every piece in every dye")
  void aDyedLeafListsEveryPieceInEveryDye() {
    assertEquals(DoorDye.values().length * 3, DYED.pieces().size());
    assertEquals(
        Identifier.of("heistcraft", "block/leaf/stained_glass_door/black/c"),
        DYED.pieces().get(DYED.pieces().size() - 1));
  }

  @ParameterizedTest
  @ValueSource(strings = {"[]", "[\"red\"]", "[\"undyed\",\"red\"]"})
  @DisplayName("an index whose dyes are not the door dyes is refused")
  void anIndexWithOtherDyesIsRefused(final String dyes) {
    assertThrows(
        JsonParseException.class,
        () ->
            LeafIndex.parse(
                "stained_glass_door",
                JsonParser.parseString(
                        "{\"sizes\":{\"1x2\":{\"left\":[\"a\",\"b\"],\"right\":[\"c\",\"a\"]}},"
                            + "\"dyes\":"
                            + dyes
                            + "}")
                    .getAsJsonObject()));
  }

  @ParameterizedTest
  @CsvSource({"1, 2, 0, 0", "2, 1, 0, 0", "2, 2, 2, 0", "2, 2, -1, 0", "2, 2, 0, 2", "2, 2, 0, -1"})
  @DisplayName("a cell outside the leaf, or a size smaller than any composed, has no piece")
  void aSizeOrCellTheIndexLacksHasNoPiece(
      final int leafWidth, final int height, final int column, final int row) {
    assertEquals(
        Optional.empty(),
        INDEX.piece(leafWidth, height, column, row, DoorHinge.LEFT, DoorDye.UNDYED));
  }

  @Test
  @DisplayName("an unhinged leaf needs only its left pieces and has no right one")
  void anUnhingedLeafNeedsOnlyItsLeftPieces() {
    final LeafIndex panel =
        LeafIndex.parse(
            "shoji_door",
            JsonParser.parseString(
                    "{\"hinged\":false,\"sizes\":{\"1x2\":{\"left\":[\"a\",\"b\"]}}}")
                .getAsJsonObject());
    assertEquals(
        Optional.of(Identifier.of("heistcraft", "block/leaf/shoji_door/b")),
        panel.piece(1, 2, 0, 1, DoorHinge.LEFT, DoorDye.UNDYED));
    assertEquals(Optional.empty(), panel.piece(1, 2, 0, 1, DoorHinge.RIGHT, DoorDye.UNDYED));
  }

  @Test
  @DisplayName("every piece is listed once, however many cells share it")
  void everyPieceIsListedOnce() {
    assertEquals(
        List.of("a", "b", "c", "e", "f", "g", "h"),
        INDEX.pieces().stream()
            .map(id -> id.getPath().substring("block/leaf/keep_door/".length()))
            .toList());
  }

  @ParameterizedTest
  @CsvSource({"0, LEFT, p", "1, LEFT, q", "0, RIGHT, r", "1, RIGHT, a"})
  @DisplayName("the flap cell of a leaf gets the flap piece the index names for its column")
  void theFlapCellGetsItsFlapPiece(final int column, final DoorHinge hinge, final String piece) {
    assertEquals(
        Optional.of(Identifier.of("heistcraft", "block/leaf/pet_door/" + piece)),
        FLAPPED.flapPiece(2, 2, column, hinge, DoorDye.UNDYED));
  }

  @ParameterizedTest
  @CsvSource({"2, 2, 2", "2, 2, -1", "1, 2, 0", "3, 2, 3"})
  @DisplayName("a flap the index lacks has no piece")
  void aFlapTheIndexLacksHasNoPiece(final int leafWidth, final int height, final int column) {
    assertEquals(
        Optional.empty(),
        FLAPPED.flapPiece(leafWidth, height, column, DoorHinge.LEFT, DoorDye.UNDYED));
    assertEquals(Optional.empty(), INDEX.flapPiece(2, 2, 0, DoorHinge.LEFT, DoorDye.UNDYED));
  }

  @Test
  @DisplayName("flap pieces are listed with the rest, once each")
  void flapPiecesAreListedOnce() {
    assertEquals(
        List.of("a", "b", "c", "d", "e", "f", "g", "h", "p", "q", "r"),
        FLAPPED.pieces().stream()
            .map(id -> id.getPath().substring("block/leaf/pet_door/".length()))
            .toList());
  }

  static Stream<Path> shippedIndexes() throws IOException {
    return Files.list(Path.of("src/main/resources/assets/heistcraft/door_leaves")).sorted();
  }

  @ParameterizedTest
  @MethodSource("shippedIndexes")
  @DisplayName("every shipped leaf index reads, so no door falls back to its cells in game")
  void everyShippedIndexReads(final Path file) throws IOException {
    final String style = file.getFileName().toString().replace(".json", "");
    final LeafIndex index =
        LeafIndex.parse(style, JsonParser.parseString(Files.readString(file)).getAsJsonObject());
    assertFalse(index.pieces().isEmpty(), style);
  }

  private static Identifier pet(final String piece) {
    return Identifier.of("heistcraft", "block/leaf/pet_door/" + piece);
  }

  private static LeafIndex shipped(final String style) throws IOException {
    return LeafIndex.parse(
        style,
        JsonParser.parseString(
                Files.readString(
                    Path.of("src/main/resources/assets/heistcraft/door_leaves/" + style + ".json")))
            .getAsJsonObject());
  }

  @ParameterizedTest
  @CsvSource({
    "0, 0, LEFT, a",
    "1, 0, LEFT, x",
    "2, 0, LEFT, x",
    "3, 1, LEFT, e",
    "4, 1, LEFT, f",
    "1, 1, LEFT, y",
    "1, 0, RIGHT, z"
  })
  @DisplayName("a leaf wider than any composed draws its grown pieces at the seam it grows at")
  void aWiderLeafDrawsItsGrownPiecesAtItsSeam(
      final int column, final int row, final DoorHinge hinge, final String piece) {
    assertEquals(Optional.of(pet(piece)), GROWN.piece(5, 2, column, row, hinge, DoorDye.UNDYED));
  }

  @Test
  @DisplayName("a leaf taller than any composed has no piece when its index lists no row seam")
  void aTallerLeafWithNoRowSeamHasNoPiece() {
    assertEquals(Optional.empty(), GROWN.piece(3, 3, 0, 0, DoorHinge.LEFT, DoorDye.UNDYED));
  }

  @ParameterizedTest
  @CsvSource({"0, p", "3, q", "4, r"})
  @DisplayName("a flap on a wider leaf draws the flap of the composed column it stands for")
  void aFlapOnAWiderLeafDrawsItsComposedColumn(final int column, final String piece) {
    assertEquals(
        Optional.of(pet(piece)), GROWN.flapPiece(5, 2, column, DoorHinge.LEFT, DoorDye.UNDYED));
  }

  @Test
  @DisplayName("a flap on a grown column has no piece")
  void aFlapOnAGrownColumnHasNoPiece() {
    assertEquals(Optional.empty(), GROWN.flapPiece(5, 2, 1, DoorHinge.LEFT, DoorDye.UNDYED));
  }

  @Test
  @DisplayName("grown pieces are listed with the rest, once each")
  void grownPiecesAreListedOnce() {
    assertEquals(
        List.of("a", "b", "c", "d", "e", "f", "p", "q", "r", "x", "y", "z"),
        GROWN.pieces().stream()
            .map(id -> id.getPath().substring("block/leaf/pet_door/".length()))
            .toList());
  }

  @ParameterizedTest
  @MethodSource("shippedIndexes")
  @DisplayName("every shipped leaf has a piece for every cell up to nine by nine, on each hinge")
  void everyShippedLeafHasAPieceForEveryCellUpToNineByNine(final Path file) throws IOException {
    final String style = file.getFileName().toString().replace(".json", "");
    final LeafIndex index = shipped(style);
    final int lowest =
        index.grid().sizes().keySet().stream()
            .mapToInt(key -> LeafGrid.sides(key)[1])
            .min()
            .orElseThrow();
    for (final DoorHinge hinge : DoorHinge.values()) {
      if (!index.grid().sizes().get("1x" + lowest).cells().containsKey(hinge.asString())) {
        continue;
      }
      for (int width = 1; width <= 9; width++) {
        for (int height = lowest; height <= 9; height++) {
          for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
              assertTrue(
                  index.piece(width, height, column, row, hinge, DoorDye.UNDYED).isPresent(),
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
    final LeafGrowth growth = shipped("dutch_door").grid().sizes().get("5x5").growth();
    final int composedSplit = DutchDoorParts.firstUpperRow(5);
    for (int height = 6; height <= 24; height++) {
      for (int row = 0; row < height; row++) {
        final LeafGrowth.Place place =
            LeafGrowth.place(row, height, 5, growth.rows()).orElseThrow();
        final boolean upper =
            place.grown() ? place.index() > composedSplit : place.index() >= composedSplit;
        assertEquals(DutchDoorParts.isUpper(row, height), upper, height + " high, row " + row);
      }
    }
  }

  @Test
  @DisplayName("a wider pet door draws its flap where the game puts it, on every facing")
  void aWiderPetDoorDrawsItsFlapWhereTheGamePutsIt() throws IOException {
    final LeafIndex index = shipped("pet_door");
    for (int width = 1; width <= 24; width++) {
      for (final Direction facing : Direction.Type.HORIZONTAL) {
        final int column = PetFlapColumn.of(width, facing);
        for (final int height : new int[] {2, 5, 7, 12}) {
          for (final DoorHinge hinge : DoorHinge.values()) {
            assertTrue(
                index.flapPiece(width, height, column, hinge, DoorDye.UNDYED).isPresent(),
                width + "x" + height + ", " + facing + ", " + hinge);
          }
        }
      }
    }
  }

  @ParameterizedTest
  @MethodSource("shippedIndexes")
  @DisplayName("every shipped leaf stays inside the cube limit per cell up to nine by nine")
  void everyShippedLeafStaysInsideTheCubeLimitUpToNineByNine(final Path file) throws IOException {
    final String style = file.getFileName().toString().replace(".json", "");
    final LeafGrid grid = shipped(style).grid();
    final Map<String, Long> cubes = new HashMap<>();
    for (final String hinge : List.of(LeafGrid.LEFT, LeafGrid.RIGHT)) {
      for (int width = 1; width <= 9; width++) {
        for (int height = 1; height <= 9; height++) {
          long total = 0;
          for (int column = 0; column < width; column++) {
            final Optional<String> flap = grid.flap(width, height, column, hinge);
            for (int row = 0; row < height; row++) {
              final long cell =
                  grid.piece(width, height, column, row, hinge)
                      .map(piece -> cubes(style, piece, cubes))
                      .orElse(0L);
              total +=
                  row == 0
                      ? Math.max(cell, flap.map(piece -> cubes(style, piece, cubes)).orElse(0L))
                      : cell;
            }
          }
          assertTrue(
              total <= (long) VanillaMaterialTexturesTest.CUBE_LIMIT * width * height,
              style + " draws " + total + " cubes at " + width + "x" + height + " " + hinge);
        }
      }
    }
  }

  private static long cubes(final String style, final String piece, final Map<String, Long> seen) {
    return seen.computeIfAbsent(
        piece,
        name -> {
          try {
            final JsonObject model =
                JsonParser.parseString(
                        Files.readString(
                            Path.of(
                                "src/main/resources/assets/heistcraft/models/block/leaf/"
                                    + style
                                    + "/"
                                    + name
                                    + ".json")))
                    .getAsJsonObject();
            return model.has("elements") ? (long) model.getAsJsonArray("elements").size() : 0L;
          } catch (final IOException e) {
            throw new UncheckedIOException(e);
          }
        });
  }
}
