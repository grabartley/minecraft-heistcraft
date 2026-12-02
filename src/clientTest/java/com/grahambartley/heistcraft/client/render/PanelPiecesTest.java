package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PanelPiecesTest {

  private static final BlockPos ORIGIN = new BlockPos(0, 10, 0);
  private static final Vec3d LEFT = new Vec3d(-1, 0, 0);
  private static final Vec3d RIGHT = new Vec3d(1, 0, 0);

  private static DoorStructure door(final DoorMotion motion, final int width, final int height) {
    return door(motion, Direction.NORTH, width, height);
  }

  private static DoorStructure door(
      final DoorMotion motion, final Direction facing, final int width, final int height) {
    return new DoorStructure(ORIGIN, facing, width, height, width, motion);
  }

  private static PanelPiece moving(final BlockPos pos, final Vec3d shift, final CellCut cut) {
    return PanelPiece.moving(pos, shift, cut);
  }

  private static CellCut across(final double from, final double to) {
    return CellCut.WHOLE.along(Direction.Axis.X, from, to);
  }

  @Test
  @DisplayName("a shut sideways panel draws every cell whole, where it stands")
  void aShutSidewaysPanelIsDrawnWhole() {
    final List<PanelPiece> pieces =
        PanelPieces.of(door(DoorMotion.SLIDE_TOWARD_FIRST, 2, 2), 0.0, 0.0);

    assertEquals(4, pieces.size());
    for (final PanelPiece piece : pieces) {
      assertEquals(Vec3d.ZERO, piece.shift());
      assertEquals(CellCut.WHOLE, piece.cut());
    }
  }

  @Test
  @DisplayName("a panel sliding toward the first column is cut where it leaves the doorway")
  void aPanelSlidingTowardTheFirstColumnIsCutAtTheDoorway() {
    final List<PanelPiece> pieces =
        PanelPieces.of(door(DoorMotion.SLIDE_TOWARD_FIRST, 2, 1), 0.5, 0.0);

    assertEquals(
        List.of(
            moving(ORIGIN, new Vec3d(-0.5, 0, 0), across(0.5, 1.0)),
            moving(ORIGIN.east(), new Vec3d(-0.5, 0, 0), CellCut.WHOLE)),
        pieces);
  }

  @Test
  @DisplayName("a panel sliding toward the last column is never drawn inside the wall")
  void aPanelSlidingTowardTheLastColumnStaysOutOfTheWall() {
    final List<PanelPiece> pieces =
        PanelPieces.of(door(DoorMotion.SLIDE_TOWARD_LAST, 2, 1), 1.5, 0.0);

    assertEquals(List.of(moving(ORIGIN, new Vec3d(1.5, 0, 0), across(0.0, 0.5))), pieces);
  }

  @Test
  @DisplayName("a shut portcullis draws every cell whole, where it stands")
  void aShutPortcullisIsDrawnWhole() {
    assertEquals(
        List.of(
            moving(ORIGIN, Vec3d.ZERO, CellCut.WHOLE),
            moving(ORIGIN.up(), Vec3d.ZERO, CellCut.WHOLE),
            moving(ORIGIN.up(2), Vec3d.ZERO, CellCut.WHOLE)),
        PanelPieces.of(door(DoorMotion.RISE, 1, 3), 0.0, 0.0));
  }

  @Test
  @DisplayName("a portcullis part way up is cut off at the top of its doorway")
  void aRisingPortcullisIsCutAtTheTopOfTheDoorway() {
    final Vec3d up = new Vec3d(0, 1.25, 0);

    assertEquals(
        List.of(
            moving(ORIGIN, up, CellCut.WHOLE), moving(ORIGIN.up(), up, CellCut.rows(0.0, 0.75))),
        PanelPieces.of(door(DoorMotion.RISE, 1, 3), 1.25, 0.0));
  }

  @Test
  @DisplayName("a shut roller shutter draws its slats under a housing that never moves")
  void aShutShutterIsSlatsUnderAHousing() {
    assertEquals(
        List.of(
            moving(ORIGIN, Vec3d.ZERO, CellCut.WHOLE),
            moving(ORIGIN.up(), Vec3d.ZERO, CellCut.rows(0.0, 0.75)),
            PanelPiece.head(ORIGIN.up(), 0.25)),
        PanelPieces.of(door(DoorMotion.RISE, 1, 2), 0.0, 0.25));
  }

  @Test
  @DisplayName("an open roller shutter shows only its housing, with the slats rolled away")
  void anOpenShutterShowsOnlyItsHousing() {
    assertEquals(
        List.of(PanelPiece.head(ORIGIN.up(), 0.25), PanelPiece.head(ORIGIN.east().up(), 0.25)),
        PanelPieces.of(door(DoorMotion.RISE, 2, 2), 1.75, 0.25));
  }

  @Test
  @DisplayName("a shut one wide parting door is drawn as two halves meeting in the middle")
  void aShutOneWidePartingDoorIsTwoHalves() {
    assertEquals(
        List.of(
            moving(ORIGIN, Vec3d.ZERO, across(0.0, 0.5)),
            moving(ORIGIN, Vec3d.ZERO, across(0.5, 1.0)),
            moving(ORIGIN.up(), Vec3d.ZERO, across(0.0, 0.5)),
            moving(ORIGIN.up(), Vec3d.ZERO, across(0.5, 1.0))),
        PanelPieces.of(door(DoorMotion.PART, 1, 2), 0.0, 0.0));
  }

  @Test
  @DisplayName("an open one wide parting door keeps a quarter showing at each side")
  void anOpenOneWidePartingDoorKeepsItsEdges() {
    final Vec3d left = LEFT.multiply(0.25);
    final Vec3d right = RIGHT.multiply(0.25);

    assertEquals(
        List.of(moving(ORIGIN, left, across(0.25, 0.5)), moving(ORIGIN, right, across(0.5, 0.75))),
        PanelPieces.of(door(DoorMotion.PART, 1, 1), 0.25, 0.0));
  }

  @Test
  @DisplayName(
      "each half of a wide parting door is cut off where it passes the side of the doorway")
  void eachHalfIsCutAtTheSideOfTheDoorway() {
    final Vec3d left = LEFT.multiply(0.5);
    final Vec3d right = RIGHT.multiply(0.5);

    assertEquals(
        List.of(
            moving(ORIGIN, left, across(0.5, 1.0)),
            moving(ORIGIN.east(), left, CellCut.WHOLE),
            moving(ORIGIN.east(2), right, CellCut.WHOLE),
            moving(ORIGIN.east(3), right, across(0.0, 0.5))),
        PanelPieces.of(door(DoorMotion.PART, 4, 1), 0.5, 0.0));
  }

  @Test
  @DisplayName("a door facing east or west is cut along the axis its width runs on")
  void aDoorFacingEastIsCutAlongItsWidth() {
    final List<PanelPiece> pieces =
        PanelPieces.of(door(DoorMotion.PART, Direction.EAST, 2, 1), 0.5, 0.0);

    assertEquals(CellCut.WHOLE.along(Direction.Axis.Z, 0.5, 1.0), pieces.get(0).cut());
    assertEquals(new Vec3d(0, 0, -0.5), pieces.get(0).shift());
    assertEquals(CellCut.WHOLE.along(Direction.Axis.Z, 0.0, 0.5), pieces.get(1).cut());
    assertEquals(new Vec3d(0, 0, 0.5), pieces.get(1).shift());
  }

  @Test
  @DisplayName("a parting door's head stays put while the halves part beneath it")
  void aPartingHeadStaysPut() {
    final List<PanelPiece> pieces = PanelPieces.of(door(DoorMotion.PART, 1, 1), 0.0, 0.25);

    assertEquals(
        List.of(
            moving(ORIGIN, Vec3d.ZERO, CellCut.rows(0.0, 0.75).along(Direction.Axis.X, 0.0, 0.5)),
            moving(ORIGIN, Vec3d.ZERO, CellCut.rows(0.0, 0.75).along(Direction.Axis.X, 0.5, 1.0)),
            PanelPiece.head(ORIGIN, 0.25)),
        pieces);
  }
}
