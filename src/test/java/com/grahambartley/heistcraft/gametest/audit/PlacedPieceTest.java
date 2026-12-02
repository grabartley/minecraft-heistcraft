package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PlacedPieceTest {

  private static final Template LONG = new Template("long", 5, 3, 2, List.of(), List.of());

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 2, 3})
  @DisplayName("local and world positions undo each other at every rotation")
  void localUndoesWorld(final int turns) {
    final PlacedPiece piece = new PlacedPiece(LONG, turns, 10, 20, 30);
    final int[] world = piece.world(4, 2, 1);
    assertTrue(piece.contains(world[0], world[1], world[2]));
    assertArrayEquals(new int[] {4, 2, 1}, piece.local(world[0], world[1], world[2]));
  }

  @Test
  @DisplayName("a quarter turn swaps the footprint")
  void aQuarterTurnSwapsTheSize() {
    final PlacedPiece piece = new PlacedPiece(LONG, 1, 0, 0, 0);
    assertEquals(2, piece.sizeX());
    assertEquals(5, piece.sizeZ());
  }

  @Test
  void overlapsNeedsAllThreeAxes() {
    final PlacedPiece one = new PlacedPiece(LONG, 0, 0, 0, 0);
    assertTrue(one.overlaps(new PlacedPiece(LONG, 0, 4, 0, 0)));
    assertFalse(one.overlaps(new PlacedPiece(LONG, 0, 5, 0, 0)));
    assertFalse(one.overlaps(new PlacedPiece(LONG, 0, 0, 3, 0)));
  }
}
