package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PanelPieceTest {

  @Test
  @DisplayName("a moving piece carries its shift and is drawn in the door's colour")
  void aMovingPieceIsNotFixed() {
    final PanelPiece piece = PanelPiece.moving(2, 1, new Vec3d(0.5, 0, 0), CellCut.rows(0.0, 0.5));

    assertEquals(2, piece.column());
    assertEquals(1, piece.row());
    assertFalse(piece.fixed());
    assertEquals(new Vec3d(0.5, 0, 0), piece.shift());
    assertEquals(CellCut.rows(0.0, 0.5), piece.cut());
  }

  @Test
  @DisplayName("a head stays where it stands and covers the top of its cell")
  void aHeadStaysAtTheTopOfItsCell() {
    final PanelPiece head = PanelPiece.head(2, 1, 0.25);

    assertEquals(2, head.column());
    assertEquals(1, head.row());
    assertTrue(head.fixed());
    assertEquals(Vec3d.ZERO, head.shift());
    assertEquals(CellCut.rows(0.75, 1.0), head.cut());
  }
}
