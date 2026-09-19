package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.frame.DoorOrientation;
import com.grahambartley.moredoors.structure.DoorHinges;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockPlacementTest {

  private static final double TOLERANCE = 1.0e-6;

  private static final Direction[] LEVEL = {
    Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
  };

  @Test
  @DisplayName("a lock hangs at handle height, which is where a hand reaches on any door")
  void handleHeightIsFixed() {
    assertEquals(1.0, LockPlacement.HANDLE_HEIGHT);
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("the opening runs away from the hinge, whichever side the hinge is on")
  void openingRunsAwayFromTheHinge(final Direction facing) {
    final Direction width = DoorOrientation.widthDirection(facing);

    assertEquals(
        width,
        LockPlacement.openingDirection(facing, DoorHinges.hingedAtFirstColumn(facing)),
        "a hinge on the first column opens along the width");
    assertEquals(
        width.getOpposite(),
        LockPlacement.openingDirection(facing, DoorHinges.hingedAtLastColumn(facing)),
        "a hinge on the last column opens back against the width");
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 3, 5, 16})
  @DisplayName("a lock sits the same short step in from the opening edge at every leaf width")
  void theInsetFromTheOpeningEdgeNeverChanges(final int leafWidth) {
    for (final Direction facing : LEVEL) {
      for (final DoorHinge hinge : DoorHinge.values()) {
        assertEquals(
            LockPlacement.EDGE_INSET,
            leafWidth - spanFromTheHingeEdge(facing, hinge, leafWidth),
            TOLERANCE,
            facing + " " + hinge + " at width " + leafWidth + " drifted off the opening edge");
      }
    }
  }

  private static double spanFromTheHingeEdge(
      final Direction facing, final DoorHinge hinge, final int leafWidth) {
    final Direction opening = LockPlacement.openingDirection(facing, hinge);
    final Vec3d offset = LockPlacement.offsetFrom(facing, hinge, leafWidth);
    final int sign = opening.getOffsetX() != 0 ? opening.getOffsetX() : opening.getOffsetZ();
    final double across = opening.getOffsetX() != 0 ? offset.getX() : offset.getZ();
    return (across - (sign > 0 ? 0.0 : 1.0)) * sign;
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 3, 5, 16})
  @DisplayName("a wider leaf never moves the lock up or down")
  void aWiderLeafKeepsTheSameHeight(final int leafWidth) {
    assertEquals(
        LockPlacement.HANDLE_HEIGHT,
        LockPlacement.offsetFrom(Direction.NORTH, DoorHinge.LEFT, leafWidth).getY());
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("a lock stands just clear of the leaf's front face, not out in the doorway")
  void theLockStandsProudOfTheLeafFace(final Direction facing) {
    final Vec3d offset = LockPlacement.offsetFrom(facing, DoorHinge.LEFT, 1);
    final double fromTheBackOfTheBlock =
        0.5
            + (offset.getX() - 0.5) * facing.getOffsetX()
            + (offset.getZ() - 0.5) * facing.getOffsetZ();

    assertEquals(
        LockPlacement.LEAF_THICKNESS + LockPlacement.FACE_CLEARANCE,
        fromTheBackOfTheBlock,
        TOLERANCE,
        facing + " put the lock off the leaf rather than just clear of it");
    assertTrue(
        fromTheBackOfTheBlock > LockPlacement.LEAF_THICKNESS,
        "a lock inside the leaf would be buried in the door");
    assertTrue(
        fromTheBackOfTheBlock < 0.5, "a lock past the middle of the block hangs in the doorway");
  }

  @ParameterizedTest
  @CsvSource({"0", "-1", "-16"})
  @DisplayName("a leaf narrower than a block cannot carry a lock")
  void aLeafNeedsAtLeastOneBlock(final int leafWidth) {
    assertThrows(
        IllegalArgumentException.class,
        () -> LockPlacement.offsetFrom(Direction.NORTH, DoorHinge.LEFT, leafWidth));
  }

  @Test
  @DisplayName("a one-wide door carries its lock on the far side from the hinge, not in the middle")
  void aVanillaDoorCarriesItsLockOffCentre() {
    final Vec3d offset = LockPlacement.offsetFrom(Direction.NORTH, DoorHinge.LEFT, 1);

    assertEquals(0.5 + (1 - 0.5 - LockPlacement.EDGE_INSET), offset.getX(), TOLERANCE);
    assertTrue(offset.getX() > 0.5, "the lock belongs on the opening half of the door");
  }
}
