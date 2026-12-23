package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.PickTier;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PuzzleAttemptTest {

  private static final UUID LOCK = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final BlockPos DOOR = new BlockPos(4, 65, 9);
  private static final Vec3d STOOD = new Vec3d(4.5, 65.0, 10.5);
  private static final int SWEET_SPOT = 100;
  private static final int TICKS_TO_SLIP = 10;
  private static final PickCondition FRESH = new PickCondition(24, 24);
  private static final int MISS = 10;
  private static final PickTier RATING = PickTier.IRON;
  private static final PickPuzzle PUZZLE =
      new PickPuzzle(SWEET_SPOT, new PuzzleDifficulty(5, 20, TICKS_TO_SLIP));

  private static PuzzleAttempt starting() {
    return PuzzleAttempt.starting(LOCK, World.OVERWORLD, DOOR, STOOD, PUZZLE, RATING, FRESH, 1);
  }

  private static PuzzleAttempt worked(final PuzzleAttempt from, final int ticks) {
    PuzzleAttempt attempt = from;
    for (int tick = 0; tick < ticks; tick++) {
      attempt = attempt.worked();
    }
    return attempt;
  }

  private static PuzzleAttempt turningAt(final int angle) {
    return starting().steer(new PickControl(angle, true));
  }

  private static PuzzleAttempt stuckAt(final int angle) {
    return worked(turningAt(angle), 1);
  }

  @Test
  @DisplayName("a fresh attempt rests with the lock unturned")
  void startsAtRest() {
    final PuzzleAttempt attempt = starting();

    assertEquals(PickControl.RESTING, attempt.control());
    assertEquals(0, attempt.turn());
    assertEquals(0, attempt.strain());
    assertFalse(attempt.isSolved());
    assertFalse(attempt.isStuck());
  }

  @Test
  @DisplayName("turning inside the sweet spot opens the lock, a step at a time")
  void theSweetSpotOpens() {
    final int ticksToOpen = PickPuzzle.OPEN_TURN / PuzzleAttempt.TURN_PER_TICK;

    assertFalse(worked(turningAt(SWEET_SPOT), ticksToOpen - 1).isSolved());
    assertTrue(worked(turningAt(SWEET_SPOT), ticksToOpen).isSolved());
  }

  @Test
  @DisplayName("turning away from the sweet spot sticks at the lock's limit and never opens")
  void aMissSticks() {
    final PuzzleAttempt attempt = worked(turningAt(MISS), 8);

    assertEquals(PickPuzzle.STUCK_TURN, attempt.turn());
    assertTrue(attempt.isStuck());
    assertFalse(attempt.isSolved());
  }

  @Test
  @DisplayName("not turning moves nothing, however good the aim")
  void aimingAloneDoesNothing() {
    final PuzzleAttempt attempt = worked(starting().steer(new PickControl(SWEET_SPOT, false)), 40);

    assertEquals(0, attempt.turn());
    assertFalse(attempt.isStuck());
  }

  @Test
  @DisplayName("the pick cannot move while the lock is turned")
  void theAngleIsHeldWhileTurned() {
    final PuzzleAttempt turned = worked(turningAt(MISS), 1);
    final PuzzleAttempt moved = worked(turned.steer(new PickControl(SWEET_SPOT, true)), 30);

    assertFalse(moved.isSolved(), "Moving onto the sweet spot mid turn must not count");
    assertEquals(MISS, moved.heldAngle());
  }

  @Test
  @DisplayName("once the lock springs back to rest the new aim counts")
  void aNewAimCountsAtRest() {
    final PuzzleAttempt released = stuckAt(MISS).steer(new PickControl(SWEET_SPOT, false));
    final PuzzleAttempt rested = worked(released, 2);

    assertEquals(0, rested.turn());
    assertEquals(SWEET_SPOT, rested.heldAngle());
    assertTrue(worked(rested.steer(new PickControl(SWEET_SPOT, true)), 15).isSolved());
  }

  @Test
  @DisplayName("letting go springs the lock back faster than it turned")
  void theLockSpringsBack() {
    final PuzzleAttempt turned = worked(turningAt(SWEET_SPOT), 10);
    final PuzzleAttempt released = turned.steer(new PickControl(SWEET_SPOT, false)).worked();

    assertEquals(turned.turn() - PuzzleAttempt.SPRING_PER_TICK, released.turn());
    assertFalse(released.isStuck());
  }

  @Test
  @DisplayName("holding a stuck lock builds strain until it snaps")
  void strainBuildsOnlyWhileStuck() {
    final PuzzleAttempt nearlySnapped = worked(stuckAt(MISS), TICKS_TO_SLIP - 1);

    assertFalse(nearlySnapped.hasSnapped());
    assertTrue(nearlySnapped.worked().hasSnapped());
    assertEquals(0.5f, worked(stuckAt(MISS), TICKS_TO_SLIP / 2).strainProgress());
  }

  @Test
  @DisplayName("a turning lock builds no strain")
  void turningFreelyBuildsNoStrain() {
    assertEquals(0, worked(turningAt(SWEET_SPOT), 10).strain());
  }

  @Test
  @DisplayName("letting go springs the lock back but the strain stays, however long the pause")
  void strainStaysAtRest() {
    final PuzzleAttempt strained = worked(stuckAt(MISS), 6);
    final PuzzleAttempt rested = worked(strained.steer(new PickControl(MISS, false)), 200);

    assertEquals(0, rested.turn());
    assertEquals(strained.strain(), rested.strain());
    assertEquals(strained.strainProgress(), rested.strainProgress());
  }

  @Test
  @DisplayName("short presses on a stuck lock add up to a snap")
  void shortPressesAddUpToASnap() {
    PuzzleAttempt attempt = starting();
    final int presses = TICKS_TO_SLIP / 2;
    for (int press = 0; press < presses; press++) {
      assertFalse(attempt.hasSnapped(), "Snapped too soon at press " + press);
      attempt = worked(attempt.steer(new PickControl(MISS, true)), 3);
      attempt = worked(attempt.steer(new PickControl(MISS, false)), 40);
    }

    assertTrue(attempt.hasSnapped());
  }

  @Test
  @DisplayName("a correct turn opens the lock with its strain unchanged")
  void aCorrectTurnKeepsItsStrain() {
    final PuzzleAttempt strained =
        worked(stuckAt(MISS), 4).steer(new PickControl(SWEET_SPOT, false));
    final PuzzleAttempt opened =
        worked(worked(strained, 2).steer(new PickControl(SWEET_SPOT, true)), 15);

    assertTrue(opened.isSolved());
    assertEquals(strained.strain(), opened.strain());
  }

  @Test
  @DisplayName("easing strain takes off what it is given and never goes below nothing")
  void strainCanBeEased() {
    final PuzzleAttempt strained = worked(stuckAt(MISS), 6);

    assertEquals(strained.strain() - 2, strained.eased(2).strain());
    assertEquals(0, strained.eased(strained.strain() + 5).strain());
    assertEquals(strained.strain(), strained.eased(-4).strain());
  }

  @Test
  @DisplayName(
      "strain left on the pick becomes wear at the lock's rate, and a clean pick owes none")
  void leftoverStrainIsWear() {
    assertEquals(0, starting().leftoverWear());
    assertEquals(
        PickWear.leftOver(1, TICKS_TO_SLIP, FRESH), worked(stuckAt(MISS), 1).leftoverWear());
    assertTrue(worked(stuckAt(MISS), TICKS_TO_SLIP - 1).leftoverWear() < FRESH.left());
  }

  @Test
  @DisplayName("an attempt remembers the rating it was started with")
  void keepsItsRating() {
    assertEquals(RATING, stuckAt(MISS).steer(null).rating());
  }

  @Test
  @DisplayName("reloading clears the strain, keeps the sweet spot, and takes on the next pick")
  void reloadingStartsTheNextPick() {
    final PickCondition next = new PickCondition(5, 10);
    final PuzzleDifficulty harder = new PuzzleDifficulty(1, 5, 8);
    final PuzzleAttempt reloading =
        worked(stuckAt(MISS), TICKS_TO_SLIP).reloading(harder, PickTier.DIAMOND, next);

    assertEquals(0, reloading.turn());
    assertEquals(0, reloading.strain());
    assertEquals(SWEET_SPOT, reloading.puzzle().sweetSpot());
    assertEquals(harder, reloading.puzzle().difficulty());
    assertEquals(PickTier.DIAMOND, reloading.rating());
    assertEquals(next, reloading.condition());
    assertTrue(reloading.isPaused());
    assertTrue(reloading.isReloading());
  }

  @Test
  @DisplayName("reloading runs out after its ticks")
  void reloadingRunsOut() {
    PuzzleAttempt attempt = worked(stuckAt(MISS), 1).reloading(PUZZLE.difficulty(), RATING, FRESH);
    for (int tick = 0; tick < PuzzleAttempt.RELOAD_TICKS; tick++) {
      assertTrue(attempt.isPaused());
      attempt = attempt.pauseTicked();
    }

    assertFalse(attempt.isPaused());
  }

  @Test
  @DisplayName("a lock that needs two picks asks for a fresh puzzle and keeps the strain")
  void aLockCanNeedTwoPicks() {
    final PickPuzzle fresh = new PickPuzzle(30, PUZZLE.difficulty());
    final PuzzleAttempt twice =
        PuzzleAttempt.starting(LOCK, World.OVERWORLD, DOOR, STOOD, PUZZLE, RATING, FRESH, 2);

    final PuzzleAttempt next =
        worked(twice.steer(new PickControl(MISS, true)), 4).pickedOnce(fresh);

    assertTrue(twice.hasPicksLeft());
    assertFalse(next.hasPicksLeft());
    assertEquals(fresh, next.puzzle());
    assertEquals(0, next.turn());
    assertTrue(next.strain() > 0);
    assertEquals(PickFinish.HALF_DONE, next.pause().reason());
    assertTrue(next.isPaused());
    assertFalse(next.isReloading());
    assertEquals(next.strain(), next.pauseTicked().strain());
  }

  @Test
  @DisplayName("a worn pick reaches a full bar in fewer ticks")
  void aWornPickSnapsSooner() {
    final PuzzleAttempt worn =
        PuzzleAttempt.starting(
            LOCK, World.OVERWORLD, DOOR, STOOD, PUZZLE, RATING, new PickCondition(6, 24), 1);

    assertTrue(worn.strainLimit() < starting().strainLimit());
  }

  @Test
  @DisplayName("a worn pick starts with its wear on the bar and still snaps when it is full")
  void aWornPickShowsItsWearFromTheStart() {
    final PuzzleAttempt worn =
        PuzzleAttempt.starting(
            LOCK, World.OVERWORLD, DOOR, STOOD, PUZZLE, RATING, new PickCondition(12, 24), 1);

    assertEquals(0.5f, worn.shownStrain());
    assertEquals(0.0f, starting().shownStrain());
    assertEquals(1.0f, worked(worn.steer(new PickControl(MISS, true)), 6).shownStrain());
    assertTrue(worked(worn.steer(new PickControl(MISS, true)), 6).hasSnapped());
  }

  @Test
  @DisplayName("a missing control reads as a resting pick")
  void aMissingControlRests() {
    assertEquals(PickControl.RESTING, stuckAt(MISS).steer(null).control());
  }

  @Test
  @DisplayName("strain and turn are kept inside what the lock can show")
  void clampsItsNumbers() {
    final PuzzleAttempt attempt =
        new PuzzleAttempt(
            LOCK, World.OVERWORLD, DOOR, STOOD, PUZZLE, RATING, FRESH, null, 0, 400, -3, 0, null);

    assertEquals(PickPuzzle.OPEN_TURN, attempt.turn());
    assertEquals(0, attempt.strain());
    assertEquals(PickControl.RESTING, attempt.control());
  }

  @Test
  @DisplayName("an attempt is tied to the player's starting spot")
  void knowsWhenThePlayerStrayed() {
    assertFalse(starting().strayedFrom(STOOD.add(1.0, 0.0, 0.0), 3.0));
    assertTrue(starting().strayedFrom(STOOD.add(4.0, 0.0, 0.0), 3.0));
    assertTrue(starting().strayedFrom(null, 3.0));
  }

  @Test
  @DisplayName("an attempt without its lock, door, puzzle, or rating is refused")
  void refusesAPartialAttempt() {
    assertThrows(
        IllegalArgumentException.class,
        () -> PuzzleAttempt.starting(null, World.OVERWORLD, DOOR, STOOD, PUZZLE, RATING, FRESH, 1));
    assertThrows(
        IllegalArgumentException.class,
        () -> PuzzleAttempt.starting(LOCK, World.OVERWORLD, DOOR, STOOD, null, RATING, FRESH, 1));
    assertThrows(
        IllegalArgumentException.class,
        () -> PuzzleAttempt.starting(LOCK, World.OVERWORLD, DOOR, STOOD, PUZZLE, null, FRESH, 1));
  }
}
