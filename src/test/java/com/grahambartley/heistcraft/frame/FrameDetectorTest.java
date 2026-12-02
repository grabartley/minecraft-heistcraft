package com.grahambartley.heistcraft.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.MultiBlockConfig;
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

  private static Stream<Direction> facings() {
    return Stream.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
  }

  private static Stream<Arguments> everySupportedSize() {
    return facings()
        .flatMap(
            facing ->
                Stream.iterate(MultiBlockConfig.DEFAULT.minDoorWidth(), w -> w + 1)
                    .limit(
                        MultiBlockConfig.DEFAULT.maxDoorWidth()
                            - MultiBlockConfig.DEFAULT.minDoorWidth()
                            + 1)
                    .flatMap(
                        width ->
                            Stream.iterate(MultiBlockConfig.DEFAULT.minDoorHeight(), h -> h + 1)
                                .limit(
                                    MultiBlockConfig.DEFAULT.maxDoorHeight()
                                        - MultiBlockConfig.DEFAULT.minDoorHeight()
                                        + 1)
                                .map(height -> Arguments.of(facing, width, height))));
  }

  private static MultiBlockConfig bounds(
      final int minHeight, final int maxHeight, final int minWidth, final int maxWidth) {
    return new MultiBlockConfig(minHeight, maxHeight, minWidth, maxWidth, true);
  }

  private static FrameDetection detect(
      final OpeningSpace space, final BlockPos clicked, final Direction facing) {
    return detect(space, clicked, facing, MultiBlockConfig.DEFAULT);
  }

  private static FrameDetection detect(
      final OpeningSpace space,
      final BlockPos clicked,
      final Direction facing,
      final MultiBlockConfig limits) {
    return FrameDetector.detect(space, clicked, facing, limits);
  }

  private static Opening detected(
      final OpeningSpace space, final BlockPos clicked, final Direction facing) {
    return openingOf(detect(space, clicked, facing));
  }

  private static Opening openingOf(final FrameDetection detection) {
    if (detection instanceof FrameDetection.Detected found) {
      return found.opening();
    }
    throw new AssertionError("Expected an opening but got " + detection);
  }

  @ParameterizedTest
  @MethodSource("everySupportedSize")
  @DisplayName("a clean opening is detected at exactly its own size, from any approach angle")
  void cleanOpeningIsDetectedExactly(final Direction facing, final int width, final int height) {
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, width, height);

    final Opening opening = detected(space, BASE, facing);

    assertEquals(new Opening(BASE, facing, width, height), opening);
  }

  @ParameterizedTest
  @MethodSource("facings")
  @DisplayName("the opening runs across the wall, not through it")
  void widthRunsAcrossTheWall(final Direction facing) {
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 3, 2);

    final Opening opening = detected(space, BASE.offset(widthDirection), facing);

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
        detected(space, BASE.offset(widthDirection, clickedColumn), Direction.NORTH);

    assertEquals(new Opening(BASE, Direction.NORTH, 3, 3), opening);
  }

  @Test
  @DisplayName("clicking partway up an opening still fills it from the floor")
  void clickingHighInTheOpeningStillStartsAtTheFloor() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 2, 4);

    final Opening opening = detected(space, BASE.up(3), Direction.NORTH);

    assertEquals(new Opening(BASE, Direction.NORTH, 2, 4), opening);
  }

  @Test
  @DisplayName("a vanilla sized doorway is detected as one, so ordinary doors still work")
  void vanillaSizedDoorwayIsDetected() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.SOUTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 1, 2);

    assertEquals(new Opening(BASE, Direction.SOUTH, 1, 2), detected(space, BASE, Direction.SOUTH));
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

    final Opening opening = detected(space, BASE, Direction.NORTH);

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

    final Opening opening = detected(space, BASE, Direction.NORTH);

    assertEquals(new Opening(BASE, Direction.NORTH, 1, 3), opening);
  }

  @Test
  @DisplayName("a gap too short to walk through is not a doorway")
  void aGapShorterThanTheMinimumIsRefused() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 3, 1);

    assertEquals(
        new FrameDetection.Refused(RefusalReason.OPENING_TOO_SMALL),
        detect(space, BASE, Direction.NORTH));
  }

  @Test
  @DisplayName("a solid block is not an opening, so nothing is detected there")
  void aSolidPositionIsNotAnOpening() {
    assertEquals(
        new FrameDetection.Refused(RefusalReason.NOT_AN_OPENING),
        detect(OpeningSpaceFixture.empty(), BASE, Direction.NORTH));
  }

  @Test
  @DisplayName("an opening wider than the maximum yields a maximum width centred on the click")
  void anOversizedOpeningIsCentredOnTheClick() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final BlockPos clicked = BASE.offset(widthDirection, 5);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 11, 5);

    final Opening opening = detected(space, clicked, Direction.NORTH);

    assertEquals(MultiBlockConfig.DEFAULT.maxDoorWidth(), opening.width());
    assertEquals(clicked.offset(widthDirection, -2), opening.origin());
  }

  @Test
  @DisplayName("an opening taller than the maximum is cut to the maximum height")
  void anOversizedOpeningIsCutToTheMaximumHeight() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 2, 9);

    assertEquals(
        MultiBlockConfig.DEFAULT.maxDoorHeight(), detected(space, BASE, Direction.NORTH).height());
  }

  @ParameterizedTest
  @CsvSource({"2, 2", "3, 3", "4, 4", "5, 5", "2, 5", "5, 2"})
  @DisplayName("a lowered configured maximum is what bounds the opening")
  void configuredMaximumsBoundTheOpening(final int maxWidth, final int maxHeight) {
    final MultiBlockConfig bounded =
        new MultiBlockConfig(
            MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
            maxHeight,
            MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
            maxWidth,
            true);
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 9, 9);

    final Opening opening = openingOf(detect(space, BASE, Direction.NORTH, bounded));

    assertEquals(maxWidth, opening.width());
    assertEquals(maxHeight, opening.height());
  }

  @Test
  @DisplayName("a doorway whose floor is out of reach is refused rather than left floating")
  void anOpeningWhoseFloorIsOutOfReachIsRefused() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 1, 9);

    assertEquals(
        new FrameDetection.Refused(RefusalReason.NO_GROUND_IN_REACH),
        detect(space, BASE.up(8), Direction.NORTH));
  }

  @Test
  @DisplayName("a doorway taller than any door is still found from its floor when clicked low")
  void aTallOpeningClickedLowIsFoundFromItsFloor() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 1, 9);

    final Opening opening = detected(space, BASE.up(4), Direction.NORTH);

    assertEquals(
        new Opening(BASE, Direction.NORTH, 1, MultiBlockConfig.DEFAULT.maxDoorHeight()), opening);
  }

  @Test
  @DisplayName("a tall doorway is not lost to a shallow alcove beside it")
  void aTallDoorwayIsNotLostToAnAlcove() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty()
            .openColumn(BASE, widthDirection, 0, 5)
            .openColumn(BASE, widthDirection, 1, 2);

    final Opening opening = detected(space, BASE, Direction.NORTH);

    assertEquals(new Opening(BASE, Direction.NORTH, 1, 5), opening);
  }

  @Test
  @DisplayName("the widest rectangle wins when two of them fill the same area")
  void theWidestRectangleWinsOnATie() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty()
            .openColumn(BASE, widthDirection, 0, 4)
            .openColumn(BASE, widthDirection, 1, 2);

    final Opening opening = detected(space, BASE, Direction.NORTH);

    assertEquals(new Opening(BASE, Direction.NORTH, 2, 2), opening);
  }

  @Test
  @DisplayName("a recess never costs the doorway beside it its height, however wide the run")
  void aRecessDoesNotStealTheDoorwaysHeight() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty()
            .openColumn(BASE, widthDirection, -2, 2)
            .openColumn(BASE, widthDirection, -1, 2)
            .openColumn(BASE, widthDirection, 0, 3)
            .openColumn(BASE, widthDirection, 1, 3)
            .openColumn(BASE, widthDirection, 2, 3)
            .openColumn(BASE, widthDirection, 3, 3);

    final Opening opening = detected(space, BASE, Direction.NORTH);

    assertEquals(new Opening(BASE, Direction.NORTH, 4, 3), opening);
  }

  @Test
  @DisplayName("a doorway at the maximum width keeps it when a nook sits beside it")
  void aNookDoesNotShrinkAMaximumWidthDoorway() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpaceFixture space =
        OpeningSpaceFixture.empty().openColumn(BASE, widthDirection, -1, 2);
    for (int column = 0; column < MultiBlockConfig.DEFAULT.maxDoorWidth(); column++) {
      space.openColumn(BASE, widthDirection, column, 4);
    }

    final Opening opening = detected(space, BASE, Direction.NORTH);

    assertEquals(
        new Opening(BASE, Direction.NORTH, MultiBlockConfig.DEFAULT.maxDoorWidth(), 4), opening);
  }

  @Test
  @DisplayName("a lowered maximum width still lands on the doorway rather than the nook")
  void aLoweredMaximumStillPrefersTheDoorway() {
    final MultiBlockConfig bounded =
        new MultiBlockConfig(
            MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
            5,
            MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
            3,
            true);
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty()
            .openColumn(BASE, widthDirection, -1, 2)
            .openColumn(BASE, widthDirection, 0, 3)
            .openColumn(BASE, widthDirection, 1, 3)
            .openColumn(BASE, widthDirection, 2, 3);

    final Opening opening = openingOf(detect(space, BASE, Direction.NORTH, bounded));

    assertEquals(new Opening(BASE, Direction.NORTH, 3, 3), opening);
  }

  @Test
  @DisplayName("a column with no ground under it is not part of the doorway beside it")
  void aColumnWithNoGroundIsNotPartOfTheOpening() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty()
            .openColumn(BASE, widthDirection, 0, 3)
            .openColumn(BASE.down(), widthDirection, 1, 4)
            .openColumn(BASE, widthDirection, 2, 3);

    assertEquals(new Opening(BASE, Direction.NORTH, 1, 3), detected(space, BASE, Direction.NORTH));
    assertEquals(
        new Opening(BASE.down().offset(widthDirection), Direction.NORTH, 1, 4),
        detected(space, BASE.offset(widthDirection), Direction.NORTH));
  }

  @Test
  @DisplayName("a doorway floating over a drop is not joined to the one standing beside it")
  void aDoorwayOverADropIsNotJoined() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty()
            .openColumn(BASE, widthDirection, 0, 3)
            .openColumn(BASE.down(2), widthDirection, 1, 6);

    assertEquals(new Opening(BASE, Direction.NORTH, 1, 3), detected(space, BASE, Direction.NORTH));
    assertEquals(
        new Opening(
            BASE.down(2).offset(widthDirection),
            Direction.NORTH,
            1,
            MultiBlockConfig.DEFAULT.maxDoorHeight()),
        detected(space, BASE.offset(widthDirection), Direction.NORTH));
  }

  @Test
  @DisplayName("an even maximum width puts its extra column on the same side every time")
  void anEvenMaximumWidthIsBiasedConsistently() {
    final MultiBlockConfig bounded =
        new MultiBlockConfig(
            MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
            5,
            MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
            4,
            true);
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final BlockPos clicked = BASE.offset(widthDirection, 5);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 11, 3);

    final Opening opening = openingOf(detect(space, clicked, Direction.NORTH, bounded));

    assertEquals(4, opening.width());
    assertEquals(clicked.offset(widthDirection, -2), opening.origin());
  }

  @ParameterizedTest
  @CsvSource({"3, 2", "4, 3", "5, 4"})
  @DisplayName("an opening shorter than the configured minimum is refused as too small")
  void anOpeningBelowTheMinimumHeightIsRefused(final int minHeight, final int available) {
    final MultiBlockConfig bounded = new MultiBlockConfig(minHeight, 5, 1, 5, true);
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 3, available);

    assertEquals(
        new FrameDetection.Refused(RefusalReason.OPENING_TOO_SMALL),
        detect(space, BASE, Direction.NORTH, bounded));
  }

  @ParameterizedTest
  @CsvSource({"2, 1", "3, 2", "5, 4"})
  @DisplayName("an opening narrower than the configured minimum is refused as too small")
  void anOpeningBelowTheMinimumWidthIsRefused(final int minWidth, final int available) {
    final MultiBlockConfig bounded = new MultiBlockConfig(2, 5, minWidth, 5, true);
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, available, 3);

    assertEquals(
        new FrameDetection.Refused(RefusalReason.OPENING_TOO_SMALL),
        detect(space, BASE, Direction.NORTH, bounded));
  }

  @Test
  @DisplayName("an opening exactly at the configured minimum is accepted, not refused")
  void anOpeningExactlyAtTheMinimumIsAccepted() {
    final MultiBlockConfig bounded = bounds(3, 5, 2, 5);
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 2, 3);

    assertEquals(
        new Opening(BASE, Direction.NORTH, 2, 3),
        openingOf(detect(space, BASE, Direction.NORTH, bounded)));
  }

  @Test
  @DisplayName("raising the minimum turns a doorway that placed into one that no longer does")
  void raisingTheMinimumChangesTheAnswerForTheSameDoorway() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 1, 2);

    assertEquals(
        new Opening(BASE, Direction.NORTH, 1, 2),
        openingOf(detect(space, BASE, Direction.NORTH, MultiBlockConfig.DEFAULT)));
    assertEquals(
        new FrameDetection.Refused(RefusalReason.OPENING_TOO_SMALL),
        detect(space, BASE, Direction.NORTH, bounds(3, 5, 1, 5)));
  }

  @Test
  @DisplayName("a minimum configured above the maximum still places at the maximum")
  void aMinimumAboveTheMaximumStillPlaces() {
    final MultiBlockConfig impossible = bounds(5, 3, 5, 2);
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 9, 9);

    final Opening opening = openingOf(detect(space, BASE, Direction.NORTH, impossible));

    assertEquals(2, opening.width());
    assertEquals(3, opening.height());
  }

  @Test
  @DisplayName("a column below the configured minimum height bounds the width")
  void aColumnBelowTheConfiguredMinimumBoundsTheWidth() {
    final MultiBlockConfig bounded = bounds(4, 5, 1, 5);
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpace space =
        OpeningSpaceFixture.empty()
            .openColumn(BASE, widthDirection, 0, 4)
            .openColumn(BASE, widthDirection, 1, 3);

    assertEquals(
        new Opening(BASE, Direction.NORTH, 1, 4),
        openingOf(detect(space, BASE, Direction.NORTH, bounded)));
  }

  @Test
  @DisplayName("detection never looks further than the largest door it could place")
  void detectionStaysWithinItsBudget() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpaceFixture space =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 41, 41);

    detect(space, BASE, Direction.NORTH);

    final int floorProbes = MultiBlockConfig.DEFAULT.maxDoorHeight() + 1;
    final int widthProbes =
        2
            * (MultiBlockConfig.DEFAULT.maxDoorWidth() - 1)
            * (MultiBlockConfig.DEFAULT.minDoorHeight() + 1);
    final int columnProbes =
        (2 * MultiBlockConfig.DEFAULT.maxDoorWidth() - 1)
            * MultiBlockConfig.DEFAULT.maxDoorHeight();
    assertTrue(
        space.questionsAsked() <= floorProbes + widthProbes + columnProbes,
        "Asked " + space.questionsAsked() + " questions about the world");
  }

  @Test
  @DisplayName("a click costs the same whether the wall is small or enormous")
  void costDoesNotGrowWithTheBuilding() {
    final Direction widthDirection = DoorOrientation.widthDirection(Direction.NORTH);
    final OpeningSpaceFixture small =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 9, 9);
    final OpeningSpaceFixture enormous =
        OpeningSpaceFixture.empty().openRectangle(BASE, widthDirection, 81, 81);

    detect(small, BASE, Direction.NORTH);
    detect(enormous, BASE, Direction.NORTH);

    assertEquals(small.questionsAsked(), enormous.questionsAsked());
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

    assertThrows(IllegalArgumentException.class, () -> detect(space, BASE, facing));
  }
}
