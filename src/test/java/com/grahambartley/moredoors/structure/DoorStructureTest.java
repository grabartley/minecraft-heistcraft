package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.block.DoorSegment;
import java.util.List;
import java.util.Set;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DoorStructureTest {

  private static final BlockPos ORIGIN = new BlockPos(10, 64, 20);

  private static DoorStructure structure(
      final Direction facing, final int width, final int height) {
    return new DoorStructure(
        ORIGIN, facing, width, height, DoorLeafSplit.leftLeafWidth(width, true));
  }

  private static List<Arguments> sizes() {
    return List.of(
        Arguments.of(Direction.NORTH, 1, 2),
        Arguments.of(Direction.EAST, 3, 4),
        Arguments.of(Direction.SOUTH, 5, 5),
        Arguments.of(Direction.WEST, 4, 3));
  }

  @ParameterizedTest(name = "{1}x{2} facing {0}")
  @MethodSource("sizes")
  @DisplayName("a structure covers width times height distinct positions")
  void aStructureCoversEveryPositionOnce(
      final Direction facing, final int width, final int height) {
    final List<BlockPos> positions = structure(facing, width, height).positions();

    assertEquals(width * height, positions.size());
    assertEquals(positions.size(), Set.copyOf(positions).size(), "no position is listed twice");
  }

  @ParameterizedTest(name = "{1}x{2} facing {0}")
  @MethodSource("sizes")
  @DisplayName("every position a structure covers is recognised as part of it")
  void everyCoveredPositionIsRecognised(final Direction facing, final int width, final int height) {
    final DoorStructure door = structure(facing, width, height);

    for (final BlockPos pos : door.positions()) {
      assertTrue(door.contains(pos), pos + " should belong to the door");
    }
    assertFalse(door.contains(ORIGIN.down()), "the block under the door is not part of it");
    assertFalse(door.contains(ORIGIN.up(height)), "the block above the door is not part of it");
  }

  @ParameterizedTest(name = "{1}x{2} facing {0}")
  @MethodSource("sizes")
  @DisplayName("the bottom row is bottom, the top row is top, and anything between is middle")
  void segmentsFollowTheRow(final Direction facing, final int width, final int height) {
    final DoorStructure door = structure(facing, width, height);

    assertEquals(DoorSegment.BOTTOM, door.segmentAt(door.posAt(0, 0)));
    assertEquals(DoorSegment.TOP, door.segmentAt(door.posAt(0, height - 1)));
    for (int row = 1; row < height - 1; row++) {
      assertEquals(DoorSegment.MIDDLE, door.segmentAt(door.posAt(0, row)), "row " + row);
    }
  }

  @Test
  @DisplayName("a double door hinges its two leaves on opposite sides so they part in the middle")
  void aDoubleDoorHingesItsLeavesOnOppositeSides() {
    final DoorStructure door = structure(Direction.NORTH, 4, 2);

    assertTrue(door.isDouble());
    assertEquals(2, door.leftLeafWidth());
    assertEquals(2, door.rightLeafWidth());
    assertNotEquals(door.hingeForColumn(0), door.hingeForColumn(3));
    assertEquals(door.hingeForColumn(0), door.hingeForColumn(1), "the left leaf shares a hinge");
    assertEquals(door.hingeForColumn(2), door.hingeForColumn(3), "the right leaf shares a hinge");
  }

  @Test
  @DisplayName("a single leaf hinges every column the same way")
  void aSingleLeafHingesEveryColumnTheSameWay() {
    final DoorStructure door = new DoorStructure(ORIGIN, Direction.NORTH, 3, 2, 3);

    assertFalse(door.isDouble());
    assertEquals(door.hingeForColumn(0), door.hingeForColumn(2));
  }

  @Test
  @DisplayName("a leaf lookup returns only the columns of the leaf the position sits in")
  void aLeafLookupReturnsOnlyItsOwnColumns() {
    final DoorStructure door = structure(Direction.NORTH, 5, 2);

    assertEquals(3 * 2, door.leafContaining(door.posAt(0, 0)).size());
    assertEquals(2 * 2, door.leafContaining(door.posAt(4, 0)).size());
    assertFalse(door.leafContaining(door.posAt(0, 0)).contains(door.posAt(4, 0)));
  }

  @Test
  @DisplayName("a structure that cannot exist is refused rather than built wrong")
  void anImpossibleStructureIsRefused() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new DoorStructure(ORIGIN, Direction.UP, 2, 2, 1),
        "a door cannot face up");
    assertThrows(
        IllegalArgumentException.class,
        () -> new DoorStructure(ORIGIN, Direction.NORTH, 0, 2, 1),
        "a door cannot be zero wide");
    assertThrows(
        IllegalArgumentException.class,
        () -> new DoorStructure(ORIGIN, Direction.NORTH, 2, 2, 3),
        "a leaf cannot be wider than the door");
  }
}
