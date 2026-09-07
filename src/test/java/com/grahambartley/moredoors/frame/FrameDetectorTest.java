package com.grahambartley.moredoors.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.config.MultiBlockConfig;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class FrameDetectorTest {

  private static final BlockPos BASE = new BlockPos(10, 64, -20);

  private final FrameDetector detector = new FrameDetector(MultiBlockConfig.DEFAULT);

  private static Stream<Direction> facings() {
    return Stream.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
  }

  private static Stream<Arguments> everySupportedSize() {
    return facings()
        .flatMap(
            facing ->
                Stream.iterate(MultiBlockConfig.MIN_DOOR_WIDTH, w -> w + 1)
                    .limit(MultiBlockConfig.MAX_DOOR_WIDTH)
                    .flatMap(
                        width ->
                            Stream.iterate(MultiBlockConfig.MIN_DOOR_HEIGHT, h -> h + 1)
                                .limit(MultiBlockConfig.MAX_DOOR_HEIGHT - 1)
                                .map(height -> Arguments.of(facing, width, height))));
  }

  private Opening detect(final OpeningSpace space, final BlockPos clicked, final Direction facing) {
    return detector.detect(space, clicked, facing).orElseThrow();
  }

  @ParameterizedTest
  @MethodSource("everySupportedSize")
  @DisplayName("a clean opening is detected at exactly its own size, from any approach angle")
  void cleanOpeningIsDetectedExactly(final Direction facing, final int width, final int height) {
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, width, height);

    final Opening opening = detect(space, BASE, facing);

    assertEquals(new Opening(BASE, facing, width, height), opening);
  }

  @ParameterizedTest
  @MethodSource("facings")
  @DisplayName("the opening runs across the wall, not through it")
  void widthRunsAcrossTheWall(final Direction facing) {
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 3, 2);

    final Opening opening = detect(space, BASE.offset(widthDirection), facing);

    assertEquals(widthDirection.getAxis(), opening.widthDirection().getAxis());
    assertEquals(facing.getAxis(), opening.facing().getAxis());
    assertEquals(BASE, opening.origin());
  }

  @ParameterizedTest
  @CsvSource({"0", "1", "2"})
  @DisplayName("the same opening is detected wherever along it the player clicks")
  void detectionIsIndependentOfWhichColumnIsClicked(final int clickedColumn) {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 3, 3);

    final Opening opening =
        detect(space, BASE.offset(widthDirection, clickedColumn), Direction.NORTH);

    assertEquals(new Opening(BASE, Direction.NORTH, 3, 3), opening);
  }

  @Test
  @DisplayName("clicking partway up an opening still fills it from the floor")
  void clickingHighInTheOpeningStillStartsAtTheFloor() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 2, 4);

    final Opening opening = detect(space, BASE.up(3), Direction.NORTH);

    assertEquals(new Opening(BASE, Direction.NORTH, 2, 4), opening);
  }

  @Test
  @DisplayName("a vanilla sized doorway is detected as one, so ordinary doors still work")
  void vanillaSizedDoorwayIsDetected() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.SOUTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 1, 2);

    assertEquals(new Opening(BASE, Direction.SOUTH, 1, 2), detect(space, BASE, Direction.SOUTH));
  }

  @Test
  @DisplayName("an opening is only as tall as its shortest column, so it stays inside the wall")
  void irregularOpeningIsCutToItsShortestColumn() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty()
            .openColumn(BASE, widthDirection, 0, 4)
            .openColumn(BASE, widthDirection, 1, 5)
            .openColumn(BASE, widthDirection, 2, 3);

    final Opening opening = detect(space, BASE, Direction.NORTH);

    assertEquals(new Opening(BASE, Direction.NORTH, 3, 3), opening);
  }

  @Test
  @DisplayName("a column too short to stand in ends the opening rather than shrinking the door")
  void aColumnBelowTheMinimumHeightBoundsTheWidth() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty()
            .openColumn(BASE, widthDirection, 0, 3)
            .openColumn(BASE, widthDirection, 1, 1);

    final Opening opening = detect(space, BASE, Direction.NORTH);

    assertEquals(new Opening(BASE, Direction.NORTH, 1, 3), opening);
  }

  @Test
  @DisplayName("a gap too short to walk through is not a doorway")
  void aGapShorterThanTheMinimumIsRefused() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 3, 1);

    assertEquals(Optional.empty(), detector.detect(space, BASE, Direction.NORTH));
  }

  @Test
  @DisplayName("a solid block is not an opening, so nothing is detected there")
  void aSolidPositionIsNotAnOpening() {
    assertEquals(
        Optional.empty(), detector.detect(OpeningSpaceFixture.empty(), BASE, Direction.NORTH));
  }

  @Test
  @DisplayName("an opening wider than the maximum yields a maximum width centred on the click")
  void anOversizedOpeningIsCentredOnTheClick() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final BlockPos clicked = BASE.offset(widthDirection, 5);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 11, 5);

    final Opening opening = detect(space, clicked, Direction.NORTH);

    assertEquals(MultiBlockConfig.MAX_DOOR_WIDTH, opening.width());
    assertEquals(clicked.offset(widthDirection, -2), opening.origin());
  }

  @Test
  @DisplayName("an opening taller than the maximum is cut to the maximum height")
  void anOversizedOpeningIsCutToTheMaximumHeight() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 2, 9);

    assertEquals(MultiBlockConfig.MAX_DOOR_HEIGHT, detect(space, BASE, Direction.NORTH).height());
  }

  @ParameterizedTest
  @CsvSource({"2, 2", "3, 3", "4, 4", "5, 5", "2, 5", "5, 2"})
  @DisplayName("a lowered configured maximum is what bounds the opening")
  void configuredMaximumsBoundTheOpening(final int maxWidth, final int maxHeight) {
    final FrameDetector bounded =
        new FrameDetector(new MultiBlockConfig(maxHeight, maxWidth, true));
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 9, 9);

    final Opening opening = bounded.detect(space, BASE, Direction.NORTH).orElseThrow();

    assertEquals(maxWidth, opening.width());
    assertEquals(maxHeight, opening.height());
  }

  @Test
  @DisplayName("detection never looks further than the largest door it could place")
  void detectionStaysWithinItsBudget() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpaceFixture space =
        OpeningSpaceFixture.empty().openRectangle(BASE.down(20), widthDirection, 41, 41);

    detector.detect(space, BASE, Direction.NORTH);

    final int columnsReachable = MultiBlockConfig.MAX_DOOR_WIDTH + 2;
    final int rowsReachable = 2 * MultiBlockConfig.MAX_DOOR_HEIGHT;
    assertTrue(
        space.positionsInspected() <= columnsReachable * rowsReachable,
        "Inspected " + space.positionsInspected() + " positions");
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"UP", "DOWN"})
  @DisplayName("a door cannot face up or down, so detection refuses to guess")
  void verticalFacingIsRejected(final Direction facing) {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 2, 2);

    org.junit.jupiter.api.Assertions.assertThrows(
        IllegalArgumentException.class, () -> detector.detect(space, BASE, facing));
  }
}
