package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class SlidingPanelTest {

  private static Stream<Arguments> coverOfAThreeWidePanel() {
    return Stream.of(
        Arguments.of(0.0, new int[] {4, 4, 4}),
        Arguments.of(1.0, new int[] {1, 0, 0}),
        Arguments.of(0.5, new int[] {4, 3, 0}),
        Arguments.of(0.1, new int[] {4, 4, 3}),
        Arguments.of(0.9, new int[] {3, 0, 0}));
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 3, 4, 5})
  @DisplayName("an open panel stops a quarter block short so its edge is left to pull on")
  void anOpenPanelLeavesItsEdgeShowing(final int width) {
    final SlidingPanel panel = new SlidingPanel(width);

    assertEquals(width - 0.25, panel.travel(), 1.0e-9);
    assertEquals(1, panel.coverAt(0, 1.0));
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 3, 4, 5})
  @DisplayName("a closed panel fills every column of its doorway")
  void aClosedPanelFillsTheDoorway(final int width) {
    final SlidingPanel panel = new SlidingPanel(width);
    for (int column = 0; column < width; column++) {
      assertEquals(SlidingPanel.FULL_COVER, panel.coverAt(column, 0.0));
    }
  }

  @ParameterizedTest(name = "progress {0}")
  @MethodSource("coverOfAThreeWidePanel")
  @DisplayName("a column is covered in quarters, rounded up so collision never trails the panel")
  void coverIsRoundedUp(final double progress, final int[] expected) {
    final SlidingPanel panel = new SlidingPanel(3);
    for (int column = 0; column < expected.length; column++) {
      assertEquals(expected[column], panel.coverAt(column, progress), "column " + column);
    }
  }

  @Test
  @DisplayName("cover never rises as the panel opens, so opening can never trap anyone")
  void coverOnlyFallsWhileOpening() {
    final SlidingPanel panel = new SlidingPanel(4);
    for (int column = 0; column < 4; column++) {
      int previous = SlidingPanel.FULL_COVER;
      for (int step = 0; step <= 100; step++) {
        final int cover = panel.coverAt(column, step / 100.0);
        assertTrue(cover <= previous, "cover rose at step " + step + " in column " + column);
        previous = cover;
      }
    }
  }

  @Test
  @DisplayName("the offset follows progress and is held inside the panel's travel")
  void offsetFollowsProgress() {
    final SlidingPanel panel = new SlidingPanel(2);

    assertEquals(0.0, panel.offset(-1.0));
    assertEquals(0.875, panel.offset(0.5), 1.0e-9);
    assertEquals(1.75, panel.offset(2.0), 1.0e-9);
  }

  private static Stream<Arguments> coverOfAThreeHighRisingPanel() {
    return Stream.of(
        Arguments.of(0.0, new int[] {4, 4, 4}),
        Arguments.of(0.5, new int[] {4, 3, 0}),
        Arguments.of(0.9, new int[] {3, 0, 0}),
        Arguments.of(1.0, new int[] {1, 0, 0}));
  }

  @ParameterizedTest(name = "progress {0}")
  @MethodSource("coverOfAThreeHighRisingPanel")
  @DisplayName("a rising panel is covered from the top down, leaving its band in the top row")
  void aRisingPanelIsCoveredFromTheTop(final double progress, final int[] expected) {
    final SlidingPanel panel = new SlidingPanel(3);
    for (int fromTop = 0; fromTop < expected.length; fromTop++) {
      assertEquals(expected[fromTop], panel.coverAt(fromTop, progress), "row " + fromTop);
    }
  }

  @Test
  @DisplayName("a rising door's panel runs its height, and a sliding door's runs its width")
  void aPanelRunsTheWayItMoves() {
    final DoorStructure rising =
        new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 2, 4, 2, DoorMotion.RISE);
    final DoorStructure sliding =
        new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 2, 4, 2, DoorMotion.SLIDE_TOWARD_FIRST);

    assertEquals(new SlidingPanel(4), SlidingPanel.of(rising));
    assertEquals(new SlidingPanel(2), SlidingPanel.of(sliding));
  }

  @Test
  @DisplayName("a panel has to be at least one block wide")
  void aPanelHasWidth() {
    assertThrows(IllegalArgumentException.class, () -> new SlidingPanel(0));
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 3})
  @DisplayName("asking for a column outside the panel is refused")
  void aColumnOutsideThePanelIsRefused(final int column) {
    assertThrows(IllegalArgumentException.class, () -> new SlidingPanel(3).coverAt(column, 0.5));
  }

  private static Stream<Arguments> coverOfAThreeWidePartingDoor() {
    return Stream.of(
        Arguments.of(0.0, new int[] {4, 4, 4}),
        Arguments.of(0.2, new int[] {4, 2, 4}),
        Arguments.of(0.4, new int[] {4, 0, 4}),
        Arguments.of(0.6, new int[] {3, 0, 3}),
        Arguments.of(1.0, new int[] {1, 0, 1}));
  }

  @ParameterizedTest(name = "progress {0}")
  @MethodSource("coverOfAThreeWidePartingDoor")
  @DisplayName("a three wide parting door opens from its middle cell outward")
  void aThreeWidePartingDoorOpensFromTheMiddle(final double progress, final int[] expected) {
    final DoorStructure door =
        new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 3, 2, 3, DoorMotion.PART);
    final SlidingPanel panel = SlidingPanel.of(door);
    for (int column = 0; column < expected.length; column++) {
      assertEquals(
          expected[column], panel.cellCover(door, column, 0, progress), "column " + column);
    }
  }

  @Test
  @DisplayName("each half of a parting door is half the doorway long")
  void eachHalfOfAPartingDoorIsHalfTheDoorway() {
    final DoorStructure door =
        new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 3, 2, 3, DoorMotion.PART);

    assertEquals(new SlidingPanel(1.5), SlidingPanel.of(door));
    assertEquals(1.25, SlidingPanel.of(door).travel(), 1.0e-9);
  }

  @Test
  @DisplayName("an open one wide parting door leaves a quarter at each side of its one cell")
  void anOpenOneWidePartingDoorLeavesBothEdges() {
    final SlidingPanel half = new SlidingPanel(0.5);

    assertEquals(SlidingPanel.FULL_COVER, half.middleCoverAt(0.0));
    assertEquals(2, half.middleCoverAt(1.0));
  }

  @Test
  @DisplayName("a panel that ends on a cell edge has no middle cell to share")
  void aWholePanelHasNoMiddleCell() {
    assertThrows(IllegalArgumentException.class, () -> new SlidingPanel(2).middleCoverAt(0.5));
  }

  @Test
  @DisplayName("a panel shorter than half a block is refused")
  void aPanelShorterThanHalfABlockIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> new SlidingPanel(0.25));
  }
}
