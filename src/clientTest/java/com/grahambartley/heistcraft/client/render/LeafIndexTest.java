package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class LeafIndexTest {

  private static final JsonObject JSON =
      JsonParser.parseString(
              "{\"sizes\":{\"2x2\":{\"left\":[\"a\",\"b\",\"c\",\"a\"],"
                  + "\"right\":[\"e\",\"f\",\"g\",\"h\"]}}}")
          .getAsJsonObject();
  private static final LeafIndex INDEX = LeafIndex.parse("keep_door", JSON);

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
        INDEX.piece(2, 2, column, row, hinge));
  }

  @ParameterizedTest
  @CsvSource({"3, 2, 0, 0", "2, 3, 0, 0", "2, 2, 2, 0", "2, 2, -1, 0", "2, 2, 0, 2", "6, 6, 0, 0"})
  @DisplayName("a size or cell the index lacks has no piece, so the door falls back to its cells")
  void aSizeOrCellTheIndexLacksHasNoPiece(
      final int leafWidth, final int height, final int column, final int row) {
    assertEquals(Optional.empty(), INDEX.piece(leafWidth, height, column, row, DoorHinge.LEFT));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{\"sizes\":{\"2x2\":{\"left\":[\"a\"],\"right\":[\"e\",\"f\",\"g\",\"h\"]}}}",
        "{\"sizes\":{\"2x2\":{\"left\":[\"a\",\"b\",\"c\",\"d\"]}}}",
        "{\"sizes\":{\"big\":{\"left\":[],\"right\":[]}}}"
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
}
