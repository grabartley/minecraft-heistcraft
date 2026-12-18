package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.block.DoorColumn;
import com.grahambartley.heistcraft.block.SlidingPockets;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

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
  @DisplayName("a turned leaf counts its columns from its own hinge and its rows from the far end")
  void aTurnedLeafCountsFromItsOwnHingeAndTheFarEnd() {
    final DoorStructure hatch = new DoorStructure(ORIGIN, Direction.EAST, 4, 3, 2);

    assertEquals(
        List.of(0, 1, 1, 0), IntStream.range(0, 4).map(hatch::leafLocalIndex).boxed().toList());
    assertEquals(
        List.of(0, 1, 2),
        IntStream.range(0, 3).map(row -> hatch.leafLocalRow(1, row)).boxed().toList(),
        "the hinged leaf counts rows as they are");
    assertEquals(
        List.of(2, 1, 0),
        IntStream.range(0, 3).map(row -> hatch.leafLocalRow(2, row)).boxed().toList(),
        "the turned leaf counts rows from the far end");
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

  private static DoorStructure sliding(final DoorMotion motion, final int width) {
    return new DoorStructure(ORIGIN, Direction.NORTH, width, 2, width, motion);
  }

  @Test
  @DisplayName("a door built the old way swings, so saved doors from before sliding load unchanged")
  void anOldStructureSwings() {
    assertEquals(DoorMotion.SWING, new DoorStructure(ORIGIN, Direction.NORTH, 2, 2, 1).motion());
  }

  @Test
  @DisplayName("a sliding door stays inside its doorway when open, so it reserves nothing else")
  void aSlidingDoorReservesOnlyItsDoorway() {
    final DoorStructure door = sliding(DoorMotion.SLIDE_TOWARD_FIRST, 3);

    assertEquals(door.positions(), door.openPositions());
    assertTrue(door.swingOnlyPositions().isEmpty());
    assertEquals(door.positions(), door.reservedPositions());
  }

  @Test
  @DisplayName("a door sliding toward its first column pockets into the wall before that column")
  void slidingTowardTheFirstColumnPocketsBeforeIt() {
    final DoorStructure door = sliding(DoorMotion.SLIDE_TOWARD_FIRST, 2);

    assertEquals(Direction.WEST, door.pocketDirection());
    assertEquals(
        Set.of(ORIGIN.west(), ORIGIN.west().up(), ORIGIN.west(2), ORIGIN.west(2).up()),
        Set.copyOf(door.pocketPositions()));
    assertEquals(0, door.cellFromPocket(0, 1));
    assertEquals(1, door.cellFromPocket(1, 0));
  }

  @Test
  @DisplayName("a door sliding toward its last column pockets into the wall past that column")
  void slidingTowardTheLastColumnPocketsPastIt() {
    final DoorStructure door = sliding(DoorMotion.SLIDE_TOWARD_LAST, 2);

    assertEquals(Direction.EAST, door.pocketDirection());
    assertEquals(
        Set.of(ORIGIN.east(2), ORIGIN.east(2).up(), ORIGIN.east(3), ORIGIN.east(3).up()),
        Set.copyOf(door.pocketPositions()));
    assertEquals(1, door.cellFromPocket(0, 1));
    assertEquals(0, door.cellFromPocket(1, 0));
  }

  @Test
  @DisplayName("every column of a sliding door names the pocket side as its hinge")
  void aSlidingDoorHingesOnItsPocketSide() {
    for (final DoorMotion motion :
        List.of(DoorMotion.SLIDE_TOWARD_FIRST, DoorMotion.SLIDE_TOWARD_LAST)) {
      final DoorStructure door = sliding(motion, 3);
      final DoorHinge expected =
          motion == DoorMotion.SLIDE_TOWARD_LAST
              ? DoorHinges.hingedAtLastColumn(Direction.NORTH)
              : DoorHinges.hingedAtFirstColumn(Direction.NORTH);
      for (int column = 0; column < 3; column++) {
        assertEquals(expected, door.hingeForColumn(column), motion + " column " + column);
      }
    }
  }

  @Test
  @DisplayName(
      "the hinge a sliding door writes into its cells points at the same pocket it slides into")
  void theHingeInTheBlockstateAgreesWithThePocket() {
    for (final Direction facing :
        List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)) {
      for (final DoorMotion motion :
          List.of(DoorMotion.SLIDE_TOWARD_FIRST, DoorMotion.SLIDE_TOWARD_LAST)) {
        final DoorStructure door = new DoorStructure(ORIGIN, facing, 3, 2, 3, motion);
        for (int column = 0; column < 3; column++) {
          assertEquals(
              door.pocketDirection(),
              SlidingPockets.pocketDirection(facing, door.hingeForColumn(column)),
              facing + " " + motion + " column " + column);
        }
      }
    }
  }

  @Test
  @DisplayName("a swinging door has no pocket to slide into")
  void aSwingingDoorHasNoPocket() {
    assertThrows(
        IllegalStateException.class,
        () -> new DoorStructure(ORIGIN, Direction.NORTH, 2, 2, 2).pocketDirection());
  }

  @Test
  @DisplayName("a sliding door is one panel, so a split one is refused")
  void aSplitSlidingDoorIsRefused() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new DoorStructure(ORIGIN, Direction.NORTH, 4, 2, 2, DoorMotion.SLIDE_TOWARD_FIRST));
  }

  @Test
  @DisplayName("a sliding door keeps its motion through saving and loading")
  void aSlidingDoorRoundTrips() {
    final DoorStructure door = sliding(DoorMotion.SLIDE_TOWARD_LAST, 3);

    assertEquals(
        door,
        DoorStructure.CODEC
            .parse(
                JsonOps.INSTANCE,
                DoorStructure.CODEC.encodeStart(JsonOps.INSTANCE, door).getOrThrow())
            .getOrThrow());
  }

  private static DoorStructure rising(final int width, final int height) {
    return new DoorStructure(ORIGIN, Direction.NORTH, width, height, width, DoorMotion.RISE);
  }

  @Test
  @DisplayName("a rising door heads up into the top of its doorway")
  void aRisingDoorHeadsUp() {
    assertEquals(Direction.UP, rising(2, 3).pocketDirection());
  }

  @Test
  @DisplayName("a rising door counts its rows from the top, which is where the panel goes")
  void aRisingDoorCountsRowsFromTheTop() {
    final DoorStructure door = rising(2, 3);

    for (int column = 0; column < 2; column++) {
      assertEquals(2, door.cellFromPocket(column, 0));
      assertEquals(1, door.cellFromPocket(column, 1));
      assertEquals(0, door.cellFromPocket(column, 2));
    }
  }

  @Test
  @DisplayName("a rising door stays inside its doorway when open, so it reserves nothing else")
  void aRisingDoorReservesOnlyItsDoorway() {
    final DoorStructure door = rising(3, 4);

    assertEquals(door.positions(), door.openPositions());
    assertEquals(door.positions(), door.reservedPositions());
  }

  @Test
  @DisplayName("a rising door has no pocket in the wall, because it needs none")
  void aRisingDoorHasNoPocketInTheWall() {
    assertThrows(IllegalStateException.class, () -> rising(2, 2).pocketPositions());
  }

  @Test
  @DisplayName("a rising door never splits, at any width")
  void aRisingDoorNeverSplits() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new DoorStructure(ORIGIN, Direction.NORTH, 4, 2, 2, DoorMotion.RISE));
  }

  @Test
  @DisplayName("a swinging door has no cells counted from a pocket")
  void aSwingingDoorCountsNoCellsFromAPocket() {
    assertThrows(
        IllegalStateException.class,
        () -> new DoorStructure(ORIGIN, Direction.NORTH, 2, 2, 2).cellFromPocket(0, 0));
  }

  @Test
  @DisplayName("a cell stands at its closed or open position as asked")
  void aCellStandsWhereItIsAsked() {
    final DoorStructure door = new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 3, 2, 3);

    assertEquals(door.posAt(2, 1), door.cellPos(2, 1, false));
    assertEquals(door.openPosAt(2, 1), door.cellPos(2, 1, true));
  }

  @Test
  @DisplayName("rows can stand open and shut at once, each cell where its row puts it")
  void rowsCanStandOpenAndShutAtOnce() {
    final DoorStructure door = new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 3, 4, 3);

    final List<BlockPos> mixed = door.positionsWith(row -> row >= 2);

    assertEquals(door.size(), mixed.size());
    for (int column = 0; column < 3; column++) {
      for (int row = 0; row < 4; row++) {
        assertTrue(
            mixed.contains(row >= 2 ? door.openPosAt(column, row) : door.posAt(column, row)));
      }
    }
    assertEquals(door.positions(), door.positionsWith(row -> false));
    assertEquals(door.openPositions(), door.positionsWith(row -> true));
  }

  private static DoorStructure parting(final int width) {
    return new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, width, 2, width, DoorMotion.PART);
  }

  @ParameterizedTest(name = "width {0}")
  @CsvSource({"1, 0", "3, 1", "5, 2"})
  @DisplayName("a parting door of odd width has one middle column that both halves share")
  void anOddPartingDoorHasOneMiddleColumn(final int width, final int middle) {
    for (int column = 0; column < width; column++) {
      assertEquals(column == middle, parting(width).isMiddleColumn(column), "column " + column);
    }
  }

  @ParameterizedTest(name = "width {0}")
  @ValueSource(ints = {2, 4})
  @DisplayName("a parting door of even width divides on a cell edge, with no middle column")
  void anEvenPartingDoorHasNoMiddleColumn(final int width) {
    for (int column = 0; column < width; column++) {
      assertFalse(parting(width).isMiddleColumn(column));
    }
  }

  @Test
  @DisplayName("each half of a parting door heads for its own side and counts cells from it")
  void eachHalfHeadsForItsOwnSide() {
    final DoorStructure door = parting(4);

    assertEquals(Direction.WEST, door.pocketDirectionAt(0));
    assertEquals(Direction.WEST, door.pocketDirectionAt(1));
    assertEquals(Direction.EAST, door.pocketDirectionAt(2));
    assertEquals(Direction.EAST, door.pocketDirectionAt(3));
    assertEquals(1, door.cellFromPocket(1, 0));
    assertEquals(1, door.cellFromPocket(2, 0));
    assertEquals(0, door.cellFromPocket(3, 0));
  }

  @Test
  @DisplayName("each half of a parting door names its own side as its hinge")
  void eachHalfHingesOnItsOwnSide() {
    final DoorStructure door = parting(3);

    assertEquals(DoorHinges.hingedAtFirstColumn(Direction.NORTH), door.hingeForColumn(0));
    assertEquals(DoorHinges.hingedAtFirstColumn(Direction.NORTH), door.hingeForColumn(1));
    assertEquals(DoorHinges.hingedAtLastColumn(Direction.NORTH), door.hingeForColumn(2));
  }

  @Test
  @DisplayName("a parting door has no single pocket, and no pocket in the wall")
  void aPartingDoorHasNoSinglePocket() {
    assertThrows(IllegalStateException.class, () -> parting(2).pocketDirection());
    assertThrows(IllegalStateException.class, () -> parting(2).pocketPositions());
  }

  @Test
  @DisplayName("a parting door stays inside its doorway, so it reserves nothing else")
  void aPartingDoorReservesOnlyItsDoorway() {
    assertEquals(parting(3).positions(), parting(3).reservedPositions());
  }

  @Test
  @DisplayName("a parting door keeps its motion through saving and loading")
  void aPartingDoorRoundTrips() {
    final DoorStructure door = parting(3);

    assertEquals(
        door,
        DoorStructure.CODEC
            .parse(
                JsonOps.INSTANCE,
                DoorStructure.CODEC.encodeStart(JsonOps.INSTANCE, door).getOrThrow())
            .getOrThrow());
  }

  private static DoorStructure drawbridge(final Direction facing) {
    return new DoorStructure(BlockPos.ORIGIN, facing, 2, 3, 2, DoorMotion.LOWER);
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName(
      "a lowered drawbridge lies in its bottom row, reaching toward the side it was placed from")
  void aLoweredDrawbridgeReachesTowardThePlacer(final Direction facing) {
    final DoorStructure door = drawbridge(facing);
    for (int column = 0; column < 2; column++) {
      for (int row = 0; row < 3; row++) {
        assertEquals(
            door.posAt(column, 0).offset(facing.getOpposite(), row), door.openPosAt(column, row));
      }
    }
  }

  @Test
  @DisplayName("a drawbridge's deck is everything in front of its doorway, as long as it is tall")
  void aDrawbridgeDeckIsInFrontOfItsDoorway() {
    final DoorStructure door = drawbridge(Direction.NORTH);

    assertEquals(4, door.swingOnlyPositions().size());
    assertEquals(10, door.reservedPositions().size());
  }

  @Test
  @DisplayName("a drawbridge never splits and has no pocket")
  void aDrawbridgeNeverSplits() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 4, 3, 2, DoorMotion.LOWER));
    assertThrows(IllegalStateException.class, () -> drawbridge(Direction.NORTH).pocketDirection());
  }

  @Test
  @DisplayName("a hatch lies flat and stands up above its hinge row")
  void hatchLiesFlatAndStandsUp() {
    final DoorStructure hatch =
        new DoorStructure(BlockPos.ORIGIN, Direction.EAST, 3, 2, 3, DoorMotion.HATCH);

    assertEquals(new BlockPos(2, 0, 1), hatch.posAt(2, 1));
    assertEquals(new BlockPos(0, 3, 1), hatch.openPosAt(2, 1));
    assertEquals(new BlockPos(0, 1, 0), hatch.openPosAt(0, 0));
    assertTrue(hatch.openPositions().contains(BlockPos.ORIGIN));
    assertTrue(hatch.keepsClosedCell(0, 1));
    assertFalse(hatch.keepsClosedCell(1, 1));
  }
}
