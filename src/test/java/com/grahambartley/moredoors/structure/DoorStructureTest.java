package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.block.DoorColumn;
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

  @Test
  @DisplayName("each leaf of a double door swings from its own end into the space in front of it")
  void eachLeafSwingsFromItsOwnEnd() {
    final DoorStructure door = new DoorStructure(ORIGIN, Direction.NORTH, 4, 2, 2);

    assertEquals(new BlockPos(10, 64, 20), door.openPosAt(0, 0), "the left hinge stays put");
    assertEquals(new BlockPos(10, 64, 19), door.openPosAt(1, 0), "the left leaf swings forward");
    assertEquals(new BlockPos(13, 64, 20), door.openPosAt(3, 0), "the right hinge stays put");
    assertEquals(
        new BlockPos(13, 64, 19),
        door.openPosAt(2, 0),
        "the right leaf counts back from its own hinge");
  }

  @Test
  @DisplayName("a single leaf swings its whole width forward from one hinge")
  void aSingleLeafSwingsItsWholeWidthForward() {
    final DoorStructure door = new DoorStructure(ORIGIN, Direction.NORTH, 5, 2, 5);

    assertEquals(new BlockPos(10, 64, 20), door.openPosAt(0, 0));
    assertEquals(new BlockPos(10, 64, 16), door.openPosAt(4, 0), "five wide sweeps four forward");
    assertEquals(4 * 2, door.swingOnlyPositions().size(), "four new columns, two rows each");
  }

  @Test
  @DisplayName("a one wide door needs no room to swing beyond the cell it already fills")
  void aOneWideDoorNeedsNoExtraRoom() {
    final DoorStructure door = new DoorStructure(ORIGIN, Direction.NORTH, 1, 2, 1);

    assertTrue(door.swingOnlyPositions().isEmpty());
    assertEquals(door.positions().size(), door.reservedPositions().size());
  }

  @Test
  @DisplayName("each leaf frames itself, so an interior column carries no stile")
  void eachLeafFramesItself() {
    final DoorStructure single = new DoorStructure(ORIGIN, Direction.NORTH, 3, 2, 3);

    assertEquals(DoorColumn.FIRST, single.columnAt(0));
    assertEquals(DoorColumn.INNER, single.columnAt(1));
    assertEquals(DoorColumn.LAST, single.columnAt(2));

    final DoorStructure paired = new DoorStructure(ORIGIN, Direction.NORTH, 2, 2, 1);

    assertEquals(DoorColumn.ONLY, paired.columnAt(0), "a one wide leaf frames all round");
    assertEquals(DoorColumn.ONLY, paired.columnAt(1), "and so does the other one");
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
