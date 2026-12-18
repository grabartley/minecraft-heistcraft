package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.dye.DoorDye;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.Identifier;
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

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{\"sizes\":{\"2x2\":{\"left\":[\"a\"],\"right\":[\"e\",\"f\",\"g\",\"h\"]}}}",
        "{\"sizes\":{\"2x2\":{\"left\":[\"a\",\"b\",\"c\",\"d\"]}}}",
        "{\"sizes\":{\"big\":{\"left\":[],\"right\":[]}}}",
        "{\"sizes\":{\"1x2\":{\"left\":[\"a\",\"b\"],\"right\":[\"a\",\"b\"],"
            + "\"flap\":{\"left\":[\"p\",\"q\"],\"right\":[\"r\"]}}}}"
      })
  @DisplayName("an index that lacks a piece for a cell is refused whole")
  void anIndexThatLacksAPieceIsRefused(final String json) {
    assertThrows(
        JsonParseException.class,
        () -> LeafIndex.parse("keep_door", JsonParser.parseString(json).getAsJsonObject()));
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

  @ParameterizedTest
  @CsvSource({
    "0, 4, 5, 0",
    "3, 4, 5, 3",
    "0, 9, 5, 0",
    "1, 9, 5, 1",
    "2, 9, 5, 2",
    "4, 9, 5, 2",
    "6, 9, 5, 2",
    "7, 9, 5, 3",
    "8, 9, 5, 4",
    "0, 3, 2, 0",
    "1, 3, 2, 1",
    "2, 3, 2, 1"
  })
  @DisplayName("a leaf larger than any composed keeps its outer cells and repeats the centre one")
  void aLargerLeafKeepsItsOuterCellsAndRepeatsTheCentre(
      final int cell, final int cells, final int largest, final int fitted) {
    assertEquals(fitted, LeafIndex.fitted(cell, cells, largest));
  }

  @ParameterizedTest
  @CsvSource({"0, 0, a", "1, 0, b", "2, 0, b", "0, 2, c", "2, 2, a", "1, 1, a"})
  @DisplayName("a leaf larger than any composed draws the pieces of the largest composed leaf")
  void aLargerLeafDrawsThePiecesOfTheLargestComposed(
      final int column, final int row, final String piece) {
    assertEquals(
        Optional.of(Identifier.of("heistcraft", "block/leaf/keep_door/" + piece)),
        INDEX.piece(3, 3, column, row, DoorHinge.LEFT, DoorDye.UNDYED));
  }

  @Test
  @DisplayName("a flap on a leaf larger than any composed draws the flap of the largest leaf")
  void aFlapOnALargerLeafDrawsTheFlapOfTheLargestLeaf() {
    assertEquals(
        Optional.of(Identifier.of("heistcraft", "block/leaf/pet_door/q")),
        FLAPPED.flapPiece(4, 3, 3, DoorHinge.LEFT, DoorDye.UNDYED));
  }
}
