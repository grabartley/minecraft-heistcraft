package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.structure.DoorMotion;
import com.grahambartley.moredoors.structure.DoorStructure;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PanelPiecesTest {

  private static final BlockPos ORIGIN = new BlockPos(0, 10, 0);

  private static DoorStructure door(final DoorMotion motion, final int width, final int height) {
    return new DoorStructure(ORIGIN, Direction.NORTH, width, height, width, motion);
  }

  @Test
  @DisplayName("a sideways panel draws every cell whole, moved into the wall")
  void aSidewaysPanelIsDrawnWhole() {
    final List<PanelPiece> pieces =
        PanelPieces.of(door(DoorMotion.SLIDE_TOWARD_FIRST, 2, 2), 0.5, false);

    assertEquals(4, pieces.size());
    for (final PanelPiece piece : pieces) {
      assertEquals(new Vec3d(-0.5, 0, 0), piece.shift());
      assertEquals(0.0, piece.low());
      assertEquals(1.0, piece.high());
    }
  }

  @Test
  @DisplayName("a shut portcullis draws every cell whole, where it stands")
  void aShutPortcullisIsDrawnWhole() {
    final List<PanelPiece> pieces = PanelPieces.of(door(DoorMotion.RISE, 1, 3), 0.0, false);

    assertEquals(
        List.of(
            new PanelPiece(ORIGIN, Vec3d.ZERO, 0.0, 1.0),
            new PanelPiece(ORIGIN.up(), Vec3d.ZERO, 0.0, 1.0),
            new PanelPiece(ORIGIN.up(2), Vec3d.ZERO, 0.0, 1.0)),
        pieces);
  }

  @Test
  @DisplayName("a portcullis part way up is cut off at the top of its doorway")
  void aRisingPortcullisIsCutAtTheTopOfTheDoorway() {
    final Vec3d up = new Vec3d(0, 1.25, 0);

    assertEquals(
        List.of(new PanelPiece(ORIGIN, up, 0.0, 1.0), new PanelPiece(ORIGIN.up(), up, 0.0, 0.75)),
        PanelPieces.of(door(DoorMotion.RISE, 1, 3), 1.25, false));
  }

  @Test
  @DisplayName("a shut roller shutter draws its slats under a housing that never moves")
  void aShutShutterIsSlatsUnderAHousing() {
    assertEquals(
        List.of(
            new PanelPiece(ORIGIN, Vec3d.ZERO, 0.0, 1.0),
            new PanelPiece(ORIGIN.up(), Vec3d.ZERO, 0.0, 0.75),
            new PanelPiece(ORIGIN.up(), Vec3d.ZERO, 0.75, 1.0)),
        PanelPieces.of(door(DoorMotion.RISE, 1, 2), 0.0, true));
  }

  @Test
  @DisplayName("an open roller shutter shows only its housing, with the slats rolled away")
  void anOpenShutterShowsOnlyItsHousing() {
    assertEquals(
        List.of(
            new PanelPiece(ORIGIN.up(), Vec3d.ZERO, 0.75, 1.0),
            new PanelPiece(ORIGIN.east().up(), Vec3d.ZERO, 0.75, 1.0)),
        PanelPieces.of(door(DoorMotion.RISE, 2, 2), 1.75, true));
  }
}
