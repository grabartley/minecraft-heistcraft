package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.block.DrawbridgeDoorBlock;
import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockPlacementTest {

  private static final double TOLERANCE = 1.0e-6;

  private static final Direction[] LEVEL = {
    Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
  };

  @ParameterizedTest
  @CsvSource({"false, 1.0", "true, 0.25"})
  @DisplayName("a camouflage door's lock sits on the whole block shut and on the thick leaf open")
  void aCamouflageLockSitsOnWhatIsThere(final boolean open, final double thickness) {
    final Vec3d front =
        LockPlacement.offsetOnCamouflage(Direction.NORTH, DoorHinge.LEFT, 1, LockFace.FRONT, open);
    final Vec3d back =
        LockPlacement.offsetOnCamouflage(Direction.NORTH, DoorHinge.LEFT, 1, LockFace.BACK, open);

    assertEquals(
        thickness + 2.0 * LockPlacement.FACE_CLEARANCE,
        Math.abs(back.getZ() - front.getZ()),
        TOLERANCE);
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

  @Test
  @DisplayName("the two faces sit on opposite sides of the leaf, the same clearance off each")
  void bothFacesSitJustProudOfTheirOwnSide() {
    for (final Direction facing : LEVEL) {
      for (final DoorHinge hinge : DoorHinge.values()) {
        final Vec3d front = LockPlacement.offsetFrom(facing, hinge, 1, LockFace.FRONT);
        final Vec3d back = LockPlacement.offsetFrom(facing, hinge, 1, LockFace.BACK);
        final double across =
            facing.getOffsetX() != 0
                ? (front.getX() - back.getX()) * facing.getOffsetX()
                : (front.getZ() - back.getZ()) * facing.getOffsetZ();

        assertEquals(
            LockPlacement.LEAF_THICKNESS + LockPlacement.FACE_CLEARANCE * 2.0,
            across,
            TOLERANCE,
            facing + " " + hinge + " did not straddle the leaf");
      }
    }
  }

  @Test
  @DisplayName("both faces sit at the same height and the same step in from the opening edge")
  void bothFacesAgreeOnEverythingButTheirSide() {
    for (final Direction facing : LEVEL) {
      for (final DoorHinge hinge : DoorHinge.values()) {
        final Vec3d front = LockPlacement.offsetFrom(facing, hinge, 3, LockFace.FRONT);
        final Vec3d back = LockPlacement.offsetFrom(facing, hinge, 3, LockFace.BACK);
        final Direction opening = LockPlacement.openingDirection(facing, hinge);

        assertEquals(front.getY(), back.getY(), TOLERANCE, "the faces should hang level");
        assertEquals(
            opening.getOffsetX() != 0 ? front.getX() : front.getZ(),
            opening.getOffsetX() != 0 ? back.getX() : back.getZ(),
            TOLERANCE,
            facing + " " + hinge + " put the faces at different points along the leaf");
      }
    }
  }

  @Test
  @DisplayName("the back face is turned to look out the other way")
  void theBackFaceLooksTheOtherWay() {
    assertEquals(0.0f, LockFace.FRONT.turnDegrees(), TOLERANCE);
    assertEquals(180.0f, LockFace.BACK.turnDegrees(), TOLERANCE);
  }

  @Test
  @DisplayName(
      "a sliding panel is centred in the jamb, so its two locks sit either side of the middle")
  void aSlidingPanelsLocksStraddleTheMiddle() {
    for (final Direction facing : LEVEL) {
      final Vec3d front =
          LockPlacement.offsetOnSlidingPanel(facing, DoorHinge.LEFT, 1, LockFace.FRONT);
      final Vec3d back =
          LockPlacement.offsetOnSlidingPanel(facing, DoorHinge.LEFT, 1, LockFace.BACK);
      final double frontDepth =
          (front.getX() - 0.5) * facing.getOffsetX() + (front.getZ() - 0.5) * facing.getOffsetZ();
      final double backDepth =
          (back.getX() - 0.5) * facing.getOffsetX() + (back.getZ() - 0.5) * facing.getOffsetZ();

      assertEquals(
          1.5 / 16.0 + LockPlacement.FACE_CLEARANCE, frontDepth, TOLERANCE, facing + " front");
      assertEquals(-frontDepth, backDepth, TOLERANCE, facing + " back");
    }
  }

  @Test
  @DisplayName("a sliding panel's lock sits in the middle of the edge left showing when it is open")
  void aSlidingPanelsLockSitsOnTheEdgeLeftShowing() {
    final Vec3d lock =
        LockPlacement.offsetOnSlidingPanel(Direction.NORTH, DoorHinge.LEFT, 1, LockFace.FRONT);
    final Direction opening = LockPlacement.openingDirection(Direction.NORTH, DoorHinge.LEFT);
    final double fromLeadingEdge =
        0.5
            - ((lock.getX() - 0.5) * opening.getOffsetX()
                + (lock.getZ() - 0.5) * opening.getOffsetZ());

    assertEquals(0.125, fromLeadingEdge, TOLERANCE);
  }

  @Test
  @DisplayName("the plain placement is the one for a vanilla leaf against the back of its cell")
  void thePlainPlacementIsTheVanillaLeaf() {
    for (final LockFace face : LockFace.values()) {
      assertEquals(
          LockPlacement.offsetFrom(Direction.NORTH, DoorHinge.RIGHT, 2, face),
          LockPlacement.offsetFrom(
              Direction.NORTH,
              DoorHinge.RIGHT,
              2,
              face,
              LockPlacement.EDGE_INSET,
              LockPlacement.LEAF_FRONT_DEPTH,
              LockPlacement.LEAF_BACK_DEPTH));
    }
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 3, 5})
  @DisplayName("a rising panel carries its lock in the middle of the doorway, in its bottom band")
  void aRisingPanelsLockSitsInTheMiddleOfItsBottomBand(final int width) {
    for (final Direction facing : LEVEL) {
      final DoorStructure door =
          new DoorStructure(BlockPos.ORIGIN, facing, width, 2, width, DoorMotion.RISE);
      final Vec3d lock =
          LockPlacement.offsetOnRisingPanel(facing, door.hingeForColumn(0), width, LockFace.FRONT);
      final Vec3d doorwayCentre =
          Vec3d.ofBottomCenter(door.posAt(0, 0))
              .add(Vec3d.ofBottomCenter(door.posAt(width - 1, 0)))
              .multiply(0.5);
      final double along =
          facing.getAxis() == Direction.Axis.Z
              ? lock.getX() - doorwayCentre.getX()
              : lock.getZ() - doorwayCentre.getZ();

      assertEquals(0.0, along, TOLERANCE, facing + " at width " + width + " is off the middle");
      assertEquals(3.0 / 16.0, lock.getY(), TOLERANCE);
    }
  }

  @Test
  @DisplayName("a rising panel's lock sits as proud of the panel as a sliding panel's does")
  void aRisingPanelsLockSitsAtTheSameDepthAsASlidingOne() {
    for (final Direction facing : LEVEL) {
      for (final LockFace face : LockFace.values()) {
        final Vec3d rising = LockPlacement.offsetOnRisingPanel(facing, DoorHinge.LEFT, 1, face);
        final Vec3d sliding = LockPlacement.offsetOnSlidingPanel(facing, DoorHinge.LEFT, 1, face);

        assertEquals(
            sliding.getX() * Math.abs(facing.getOffsetX()),
            rising.getX() * Math.abs(facing.getOffsetX()),
            TOLERANCE);
        assertEquals(
            sliding.getZ() * Math.abs(facing.getOffsetZ()),
            rising.getZ() * Math.abs(facing.getOffsetZ()),
            TOLERANCE);
      }
    }
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 3, 5})
  @DisplayName("a parting door carries its lock on the first half, an eighth short of the middle")
  void aPartingDoorsLockSitsBesideTheMiddle(final int width) {
    for (final Direction facing : LEVEL) {
      final DoorStructure door =
          new DoorStructure(BlockPos.ORIGIN, facing, width, 2, width, DoorMotion.PART);
      final Vec3d lock =
          LockPlacement.offsetOnPartingPanel(facing, door.hingeForColumn(0), width, LockFace.FRONT);
      final Vec3d doorwayCentre =
          Vec3d.ofBottomCenter(door.posAt(0, 0))
              .add(Vec3d.ofBottomCenter(door.posAt(width - 1, 0)))
              .multiply(0.5);
      final double along =
          facing.getAxis() == Direction.Axis.Z
              ? lock.getX() - doorwayCentre.getX()
              : lock.getZ() - doorwayCentre.getZ();

      assertEquals(-0.125, along, TOLERANCE, facing + " at width " + width);
      assertEquals(LockPlacement.HANDLE_HEIGHT, lock.getY(), TOLERANCE);
    }
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 3})
  @DisplayName("a drawbridge carries its lock in the middle of its width, just off each face")
  void aDrawbridgeCarriesItsLockInTheMiddle(final int width) {
    for (final Direction facing : LEVEL) {
      final DoorStructure door =
          new DoorStructure(BlockPos.ORIGIN, facing, width, 2, width, DoorMotion.LOWER);
      final Vec3d front =
          LockPlacement.offsetOnDrawbridge(facing, door.hingeForColumn(0), width, LockFace.FRONT);
      final Vec3d back =
          LockPlacement.offsetOnDrawbridge(facing, door.hingeForColumn(0), width, LockFace.BACK);
      final Vec3d doorwayCentre =
          Vec3d.ofBottomCenter(door.posAt(0, 0))
              .add(Vec3d.ofBottomCenter(door.posAt(width - 1, 0)))
              .multiply(0.5);
      final double along =
          facing.getAxis() == Direction.Axis.Z
              ? front.getX() - doorwayCentre.getX()
              : front.getZ() - doorwayCentre.getZ();
      final double frontOut =
          (front.getX() - 0.5) * facing.getOffsetX() + (front.getZ() - 0.5) * facing.getOffsetZ();
      final double backOut =
          (back.getX() - 0.5) * facing.getOffsetX() + (back.getZ() - 0.5) * facing.getOffsetZ();

      assertEquals(0.0, along, TOLERANCE, facing + " at width " + width);
      assertEquals(0.5 + LockPlacement.FACE_CLEARANCE, frontOut, TOLERANCE, facing + " front");
      assertEquals(
          0.5 - DrawbridgeDoorBlock.THICKNESS - LockPlacement.FACE_CLEARANCE,
          backOut,
          TOLERANCE,
          facing + " back");
    }
  }
}
