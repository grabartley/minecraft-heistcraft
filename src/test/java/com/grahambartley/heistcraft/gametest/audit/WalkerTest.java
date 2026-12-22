package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class WalkerTest {

  private static final String FLOOR = "#######";

  private static Sketch floor() {
    return new Sketch()
        .layer(0, FLOOR, FLOOR, FLOOR)
        .layer(2, FLOOR, ".......", FLOOR)
        .layer(3, FLOOR, ".......", FLOOR);
  }

  private static boolean walks(final Sketch sketch, final Body body, final Stride stride) {
    return new Walker(sketch.grid(), body, stride).from(0, 1, 1).reaches(6, 1, 1);
  }

  static Stream<Arguments> oneObstacle() {
    return Stream.of(
        Arguments.of("a slab is a walk step", "...._..", Stride.STEPS_ONLY, true),
        Arguments.of("a whole block needs a jump", "...#...", Stride.STEPS_ONLY, false),
        Arguments.of("a jump clears a whole block", "...#...", Stride.WALK, true));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("oneObstacle")
  void risesAreJudgedOnRealHeights(
      final String name, final String row, final Stride stride, final boolean passes) {
    final Sketch sketch = floor().layer(1, "#######", row, "#######");
    assertEquals(passes, walks(sketch, Body.PLAYER, stride));
  }

  @Test
  @DisplayName("a block and a half cannot be jumped")
  void aBlockAndAHalfStopsAWalk() {
    final Sketch sketch =
        floor().layer(1, "#######", "...#...", "#######").layer(2, "       ", "   _   ", "       ");
    assertFalse(walks(sketch, Body.PLAYER, Stride.ESCAPE));
  }

  @Test
  @DisplayName("stairs climb a block with no jump")
  void stairsClimbWithoutAJump() {
    final Sketch sketch = floor().layer(1, "#######", "..e#...", "#######");
    assertTrue(walks(sketch, Body.PLAYER, Stride.STEPS_ONLY));
  }

  @Test
  @DisplayName(
      "a stair behind a block and a half rise cannot be walked, the Bank front steps shape")
  void aGapInTheStepsStopsAWalk() {
    final Sketch sketch =
        new Sketch()
            .layer(0, "#######", "#e#####", "#######")
            .layer(1, "#######", "..#####", "#######")
            .layer(2, "#######", "..e####", "#######")
            .layer(3, "#######", "...####", "#######");
    final WalkMap map = new Walker(sketch.grid(), Body.PLAYER, Stride.ESCAPE).from(0, 1, 1);
    assertFalse(map.reaches(3, 3, 1) || map.reaches(2, 3, 1));
  }

  @Test
  @DisplayName("a player fits under two blocks and not under one")
  void headroomIsChecked() {
    final Sketch tall =
        floor().layer(1, "#######", ".......", "#######").layer(2, "#######", ".......", "#######");
    tall.layer(3, "#######", "#######", "#######");
    assertTrue(walks(tall, Body.PLAYER, Stride.WALK));
    final Sketch low =
        floor().layer(1, "#######", ".......", "#######").layer(2, "#######", "...#...", "#######");
    assertFalse(walks(low, Body.PLAYER, Stride.WALK));
  }

  @Test
  @DisplayName("a fence cannot be stepped or jumped")
  void aFenceStopsAWalk() {
    final Sketch sketch = floor().layer(1, "#######", "...f...", "#######");
    sketch.layer(2, "#######", ".......", "#######");
    assertFalse(walks(sketch, Body.PLAYER, Stride.ESCAPE));
  }

  @Test
  @DisplayName("a three block drop is walked off and a four block drop is not")
  void dropsAreLimited() {
    final Sketch shelf = new Sketch().layer(3, "##").layer(0, "#####");
    assertTrue(new Walker(shelf.grid(), Body.PLAYER, Stride.WALK).from(0, 4, 0).reaches(4, 1, 0));
    final Sketch deep = new Sketch().layer(4, "##").layer(0, "#####");
    assertFalse(new Walker(deep.grid(), Body.PLAYER, Stride.WALK).from(0, 5, 0).reaches(4, 1, 0));
  }

  @Test
  @DisplayName("ladders climb for a player and not for a mob")
  void laddersClimb() {
    final Sketch sketch = new Sketch().layer(0, "###", "###").layer(4, "###", "###");
    sketch.layer(5, "   ", "   ");
    for (int y = 1; y <= 4; y++) {
      sketch.layer(y, " H ", "   ");
    }
    sketch.layer(4, "#H#", "#.#");
    assertTrue(new Walker(sketch.grid(), Body.PLAYER, Stride.WALK).from(1, 1, 1).reaches(0, 5, 0));
    assertFalse(new Walker(sketch.grid(), Body.TURNKEY, Stride.MOB).from(1, 1, 1).reaches(0, 5, 0));
  }

  @Test
  @DisplayName("nobody walks into lava")
  void lavaStopsAWalk() {
    final Sketch sketch =
        floor().layer(0, "#######", "###L###", "#######").layer(1, "#######", ".......", "#######");
    assertFalse(walks(sketch, Body.PLAYER, Stride.WALK));
  }

  @Test
  @DisplayName("a wide body fits a one wide hall and not a thinner gap")
  void bodiesKeepTheirWidth() {
    final AuditCell ladderSide = Sketch.cell("minecraft:ladder", "facing", "north");
    final Sketch hall = floor().layer(1, "#######", ".......", "#######");
    assertTrue(walks(hall, Body.BAILIFF, Stride.MOB));
    final Sketch narrow =
        floor()
            .use('l', ladderSide)
            .layer(1, "#######", "...l...", "#######")
            .layer(2, "#######", "...l...", "#######");
    assertFalse(walks(narrow, Body.BAILIFF, Stride.MOB));
    assertTrue(walks(narrow, Body.PLAYER, Stride.MOB));
  }

  @Test
  @DisplayName("an open door passes and a shut one does not")
  void doorsBlockByTheirShape() {
    final AuditCell shut =
        Sketch.cell("minecraft:oak_door", "facing", "east", "half", "lower", "open", "false");
    final AuditCell upper =
        Sketch.cell("minecraft:oak_door", "facing", "east", "half", "upper", "open", "false");
    final AuditCell open =
        Sketch.cell("minecraft:oak_door", "facing", "east", "half", "lower", "open", "true");
    final AuditCell openUpper =
        Sketch.cell("minecraft:oak_door", "facing", "east", "half", "upper", "open", "true");
    final Sketch closed =
        floor()
            .use('d', shut)
            .use('u', upper)
            .layer(1, "#######", "...d...", "#######")
            .layer(2, "#######", "...u...", "#######");
    assertFalse(walks(closed, Body.PLAYER, Stride.WALK));
    final Sketch swung =
        floor()
            .use('d', open)
            .use('u', openUpper)
            .layer(1, "#######", "...d...", "#######")
            .layer(2, "#######", "...u...", "#######");
    assertTrue(walks(swung, Body.PLAYER, Stride.WALK));
  }

  @Test
  @DisplayName("a step up blocked from one side is still taken from the other")
  void aBlockedStepUpStaysOpenToOtherSides() {
    final Body thin = new Body("thin", 0.2, 1.8);
    final AuditCell post = shaped(BlockShape.ofBoxes(7, 0, 0, 9, 16, 16));
    final AuditCell ceilingOnTheWest = shaped(BlockShape.ofBoxes(0, 0, 0, 6, 16, 16));
    final Sketch sketch =
        floor()
            .use('p', post)
            .use('c', ceilingOnTheWest)
            .layer(1, "#######", "...p...", "#######")
            .layer(3, "#######", "...c...", "#######");
    final Walker walker = new Walker(sketch.grid(), thin, Stride.WALK);
    final int[] west = {2, 1, 1};
    final int[] east = {4, 1, 1};
    assertFalse(walker.from(List.of(west)).reaches(3, 2, 1));
    assertTrue(walker.from(List.of(west, east)).reaches(3, 2, 1));
  }

  private static AuditCell shaped(final BlockShape shape) {
    return new AuditCell("audit:shaped", Map.of(), shape, AuditCell.Trait.PLAIN);
  }

  @Test
  @DisplayName("an early stop agrees with a full walk")
  void reachesAnyMatchesAFullWalk() {
    final Sketch sketch = floor().layer(1, "#######", "...#...", "#######");
    final Walker walker = new Walker(sketch.grid(), Body.PLAYER, Stride.STEPS_ONLY);
    assertFalse(walker.reachesAny(new int[] {0, 1, 1}, List.of(new int[] {6, 1, 1})));
    assertTrue(walker.reachesAny(new int[] {0, 1, 1}, List.of(new int[] {1, 1, 1})));
    assertTrue(walker.sameSpace(new int[] {0, 1, 1}, new int[] {1, 1, 1}));
  }

  private static WalkMap until(final Sketch sketch, final Near... goals) {
    return new Walker(sketch.grid(), Body.PLAYER, Stride.WALK)
        .untilReached(List.of(new int[] {0, 1, 1}), List.of(goals));
  }

  @Test
  @DisplayName("a walk with goals stops once it has reached them all")
  void aWalkStopsAtItsLastGoal() {
    final Sketch sketch = floor().layer(1, "#######", ".......", "#######");
    final Near close = new Near(1, 1, 1, 0, 0, 0);
    final Near further = new Near(3, 1, 1, 0, 0, 0);

    final WalkMap map = until(sketch, further, close);

    assertTrue(close.reachedBy(map));
    assertTrue(further.reachedBy(map));
    assertFalse(map.reaches(6, 1, 1));
  }

  @Test
  @DisplayName("a walk with a goal it cannot reach covers everything it can")
  void aWalkLooksEverywhereForAGoal() {
    final Sketch sketch = floor().layer(1, "#######", ".......", "#######");
    final Near close = new Near(1, 1, 1, 0, 0, 0);
    final Near outside = new Near(3, 9, 1, 0, 0, 0);

    final WalkMap map = until(sketch, close, outside);

    assertFalse(outside.reachedBy(map));
    assertEquals(
        new Walker(sketch.grid(), Body.PLAYER, Stride.WALK).from(0, 1, 1).cellsStood(),
        map.cellsStood());
  }

  @Test
  @DisplayName("an interrupted walk fails instead of giving half an answer")
  void anInterruptedWalkFails() {
    final Sketch sketch = floor().layer(1, "#######", ".......", "#######");
    Thread.currentThread().interrupt();
    try {
      assertThrows(CancellationException.class, () -> walks(sketch, Body.PLAYER, Stride.WALK));
    } finally {
      Thread.interrupted();
    }
  }
}
