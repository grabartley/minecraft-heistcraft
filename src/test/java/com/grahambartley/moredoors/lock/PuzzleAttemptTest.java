package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PuzzleAttemptTest {

  private static final UUID LOCK = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final BlockPos DOOR = new BlockPos(4, 65, 9);
  private static final Vec3d STOOD = new Vec3d(4.5, 65.0, 10.5);
  private static final int FIRST = 1;
  private static final int SECOND = 0;
  private static final PickPuzzle PUZZLE =
      new PickPuzzle(
          List.of(new LockPin(10, 2, 3), new LockPin(8, 1, 2)), List.of(FIRST, SECOND), 2);

  private static PuzzleAttempt starting() {
    return PuzzleAttempt.starting(LOCK, World.OVERWORLD, DOOR, STOOD, PUZZLE);
  }

  private static PuzzleAttempt steered(final PuzzleAttempt from, final int... controls) {
    PuzzleAttempt attempt = from;
    for (int index = 0; index < controls.length; index += 3) {
      attempt =
          attempt
              .steer(new PickControl(controls[index], controls[index + 1], controls[index + 2]))
              .attempt();
    }
    return attempt;
  }

  private static PuzzleAttempt seated(final int pin, final int tension) {
    return steered(starting(), pin, tension, 0);
  }

  private static PuzzleAttempt lifted(
      final PuzzleAttempt from, final int pin, final int tension, final int lift) {
    return steered(from, pin, tension, 0, pin, tension, lift);
  }

  private static PuzzleAttempt forcing(final int ticks) {
    PuzzleAttempt attempt = lifted(starting(), FIRST, 5, 3);
    for (int tick = 0; tick < ticks; tick++) {
      attempt = attempt.worked();
    }
    return attempt;
  }

  @ParameterizedTest
  @CsvSource({"7,NONE,0", "8,SET,1", "9,SET,1", "10,OVERSET,0", "20,OVERSET,0"})
  @DisplayName("a binding pin sets inside its window and oversets past it")
  void liftingTheBindingPin(final int lift, final PickEvent expected, final int pinsSet) {
    final PuzzleStep step = seated(FIRST, 1).steer(new PickControl(FIRST, 1, lift));

    assertEquals(expected, step.event());
    assertEquals(pinsSet, step.attempt().pinsSet());
    assertEquals(expected == PickEvent.OVERSET, step.attempt().overset());
  }

  @Test
  @DisplayName("once a pin sets, the next pin in the order is the one that binds")
  void theNextPinBindsOnceOneSets() {
    final PuzzleAttempt oneSet = lifted(starting(), FIRST, 1, 8);

    assertEquals(PinFeel.SET, oneSet.feel());
    assertEquals(PinFeel.BINDING, steered(oneSet, SECOND, 2, 0).feel());
  }

  @Test
  @DisplayName("setting the last pin in the order solves the lock")
  void solvesOnTheLastPin() {
    final PuzzleAttempt oneSet = lifted(starting(), FIRST, 1, 8);

    assertFalse(oneSet.isSolved());
    assertTrue(lifted(oneSet, SECOND, 2, 10).isSolved());
  }

  @Test
  @DisplayName("a pin lifted out of turn neither sets nor oversets")
  void aPinOutOfTurnDoesNothing() {
    final PuzzleStep step = seated(SECOND, 2).steer(new PickControl(SECOND, 2, 20));

    assertEquals(PickEvent.NONE, step.event());
    assertEquals(PinFeel.SPRINGY, step.attempt().feel());
  }

  @Test
  @DisplayName("an overset pin will not set, however carefully it is lifted, until tension drops")
  void anOversetPinWaitsForTheTensionToDrop() {
    final PuzzleAttempt overset = lifted(starting(), FIRST, 1, 12);

    assertEquals(0, lifted(overset, FIRST, 1, 8).pinsSet());
    final PuzzleStep dropped = overset.steer(new PickControl(FIRST, 0, 0));
    assertEquals(PickEvent.DROPPED, dropped.event());
    assertFalse(dropped.attempt().overset());
    assertEquals(1, lifted(dropped.attempt(), FIRST, 1, 8).pinsSet());
  }

  @Test
  @DisplayName("letting the tension go drops every pin that was set")
  void slackDropsEverySetPin() {
    final PuzzleStep dropped = lifted(starting(), FIRST, 1, 8).steer(new PickControl(SECOND, 0, 0));

    assertEquals(PickEvent.DROPPED, dropped.event());
    assertEquals(0, dropped.attempt().pinsSet());
  }

  @Test
  @DisplayName("slack tension with nothing set drops nothing")
  void slackWithNothingSetIsQuiet() {
    assertEquals(PickEvent.NONE, starting().steer(PickControl.RESTING).event());
  }

  @Test
  @DisplayName("forcing a seized pin builds strain until it slips")
  void forcingASeizedPinStrains() {
    assertEquals(PinFeel.SEIZED, forcing(0).feel());
    assertFalse(forcing(PuzzleAttempt.TICKS_TO_STRAIN - 1).hasStrained());
    assertTrue(forcing(PuzzleAttempt.TICKS_TO_STRAIN).hasStrained());
    assertEquals(1.0f, forcing(PuzzleAttempt.TICKS_TO_STRAIN * 2).strainProgress());
  }

  @Test
  @DisplayName("easing off a seized pin lets the strain go faster than it built")
  void easingOffLetsStrainGo() {
    PuzzleAttempt eased = steered(forcing(10), FIRST, 5, 0);
    eased = eased.worked();

    assertEquals(10 - PuzzleAttempt.EASING_PER_TICK, eased.strain());
    assertEquals(0, forcing(10).eased().strain());
  }

  @Test
  @DisplayName("probing a springy or binding pin never strains the pick")
  void onlyForcingStrains() {
    assertEquals(0, lifted(starting(), SECOND, 2, 20).worked().strain());
    assertEquals(0, lifted(starting(), FIRST, 1, 5).worked().strain());
  }

  @Test
  @DisplayName("the pin rises only as far as the lock lets it")
  void showsTheLiftTheLockAllows() {
    assertEquals(5, lifted(starting(), FIRST, 1, 5).liftShown());
    assertEquals(0, lifted(starting(), FIRST, 5, 5).liftShown());
    assertEquals(PuzzleDifficulty.LIFT_TOP, lifted(starting(), FIRST, 1, 12).liftShown());
    assertEquals(0, lifted(starting(), FIRST, 1, 8).liftShown());
  }

  @ParameterizedTest
  @CsvSource({"0,0.0", "2,0.0", "5,0.5", "7,0.8333333"})
  @DisplayName("a binding pin feels closer the nearer it is lifted to its shear line")
  void closenessGrowsTowardTheShearLine(final int lift, final float expected) {
    assertEquals(expected, steered(starting(), FIRST, 1, lift).closeness(), 1.0e-5f);
  }

  @Test
  @DisplayName("a pin that is not binding gives nothing away about its shear line")
  void onlyABindingPinFeelsClose() {
    assertEquals(0.0f, lifted(starting(), SECOND, 2, 7).closeness());
    assertEquals(0.0f, lifted(starting(), FIRST, 5, 7).closeness());
  }

  @Test
  @DisplayName("an attempt knows when the player has wandered away from where they started")
  void noticesAPlayerStraying() {
    assertFalse(starting().strayedFrom(STOOD.add(1.0, 0.0, 0.0), 2.0));
    assertTrue(starting().strayedFrom(STOOD.add(8.0, 0.0, 0.0), 2.0));
    assertTrue(starting().strayedFrom(null, 2.0));
  }

  @Test
  @DisplayName("an attempt without a lock, a world, a door, a player, or a puzzle is refused")
  void refusesAnIncompleteAttempt() {
    assertThrows(
        IllegalArgumentException.class,
        () -> PuzzleAttempt.starting(null, World.OVERWORLD, DOOR, STOOD, PUZZLE));
    assertThrows(
        IllegalArgumentException.class,
        () -> PuzzleAttempt.starting(LOCK, null, DOOR, STOOD, PUZZLE));
    assertThrows(
        IllegalArgumentException.class,
        () -> PuzzleAttempt.starting(LOCK, World.OVERWORLD, null, STOOD, PUZZLE));
    assertThrows(
        IllegalArgumentException.class,
        () -> PuzzleAttempt.starting(LOCK, World.OVERWORLD, DOOR, null, PUZZLE));
    assertThrows(
        IllegalArgumentException.class,
        () -> PuzzleAttempt.starting(LOCK, World.OVERWORLD, DOOR, STOOD, null));
    assertFalse(starting().isIn(null));
  }

  @Test
  @DisplayName("an attempt never counts more pins set than the lock has")
  void clampsThePinsSet() {
    final PuzzleAttempt attempt =
        new PuzzleAttempt(LOCK, World.OVERWORLD, DOOR, STOOD, PUZZLE, 9, false, null, -4);

    assertEquals(PUZZLE.size(), attempt.pinsSet());
    assertEquals(PickControl.RESTING, attempt.control());
    assertEquals(0, attempt.strain());
  }

  @Test
  @DisplayName("a pin lifted in one go from another pin is not judged until it rises again")
  void aLiftCarriedFromAnotherPinIsNotJudged() {
    final PuzzleStep step = seated(SECOND, 1).steer(new PickControl(FIRST, 1, 8));

    assertEquals(PickEvent.NONE, step.event());
    assertEquals(PickEvent.SET, step.attempt().steer(new PickControl(FIRST, 1, 9)).event());
  }

  @Test
  @DisplayName("easing a seized pin into its band under a raised lift sets nothing")
  void aHiddenLiftNeverSetsOnATensionChange() {
    final PuzzleStep eased = lifted(starting(), FIRST, 5, 9).steer(new PickControl(FIRST, 1, 9));

    assertEquals(PickEvent.NONE, eased.event());
    assertEquals(0, eased.attempt().pinsSet());
  }

  @Test
  @DisplayName("lowering a binding pin is never judged, only lifting it")
  void loweringIsNeverJudged() {
    final PuzzleAttempt raised = lifted(starting(), FIRST, 1, 6);

    assertEquals(PickEvent.NONE, raised.steer(new PickControl(FIRST, 1, 2)).event());
  }
}
