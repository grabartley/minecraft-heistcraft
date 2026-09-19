package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class LockConfigTest {

  private static final LockConfig FIDDLED =
      LockConfig.DEFAULT
          .withKeyringCapacity(9)
          .withPickDurations(new PickDurations(20, 30, 40, 50))
          .withPickBreakChance(0.75f);

  @Test
  @DisplayName("locks and lockpicking are both on by default, with room on a ring for a dozen keys")
  void documentedDefaults() {
    assertTrue(LockConfig.DEFAULT.locksEnabled());
    assertTrue(LockConfig.DEFAULT.lockpickingEnabled());
    assertTrue(LockConfig.DEFAULT.dropLockOnBreak());
    assertEquals(LockConfig.DEFAULT_KEYRING_CAPACITY, LockConfig.DEFAULT.keyringCapacity());
    assertEquals(PickDurations.DEFAULT, LockConfig.DEFAULT.pickDurations());
    assertEquals(LockConfig.DEFAULT_PICK_BREAK_CHANCE, LockConfig.DEFAULT.pickBreakChance());
  }

  @ParameterizedTest
  @CsvSource({
    "true,true,true",
    "true,false,true",
    "false,true,false",
    "false,false,true",
    "true,true,false"
  })
  @DisplayName("every lock toggle is configured independently of the others")
  void togglesAreIndependent(
      final boolean locks, final boolean lockpicking, final boolean dropping) {
    final LockConfig config =
        LockConfig.DEFAULT
            .withLocksEnabled(locks)
            .withLockpickingEnabled(lockpicking)
            .withDropLockOnBreak(dropping);

    assertEquals(locks, config.locksEnabled());
    assertEquals(lockpicking, config.lockpickingEnabled());
    assertEquals(dropping, config.dropLockOnBreak());
  }

  @ParameterizedTest
  @CsvSource({"1,1", "12,12", "64,64"})
  @DisplayName("a keyring capacity inside the allowed range is kept as it was given")
  void keepsAnAllowedCapacity(final int requested, final int expected) {
    assertEquals(expected, LockConfig.DEFAULT.withKeyringCapacity(requested).keyringCapacity());
  }

  @ParameterizedTest
  @CsvSource({"0,1", "-40,1", "65,64", "1000,64"})
  @DisplayName("a keyring capacity outside the allowed range is pulled back into it")
  void clampsAnImpossibleCapacity(final int requested, final int expected) {
    assertEquals(expected, LockConfig.DEFAULT.withKeyringCapacity(requested).keyringCapacity());
  }

  @ParameterizedTest
  @CsvSource({"0.0,0.0", "0.25,0.25", "1.0,1.0"})
  @DisplayName("a break chance inside the allowed range is kept as it was given")
  void keepsAnAllowedBreakChance(final float requested, final float expected) {
    assertEquals(expected, LockConfig.DEFAULT.withPickBreakChance(requested).pickBreakChance());
  }

  @ParameterizedTest
  @CsvSource({"-0.5,0.0", "1.5,1.0", "-100.0,0.0", "100.0,1.0"})
  @DisplayName("a break chance outside the allowed range is pulled back into it")
  void clampsAnImpossibleBreakChance(final float requested, final float expected) {
    assertEquals(expected, LockConfig.DEFAULT.withPickBreakChance(requested).pickBreakChance());
  }

  @Test
  @DisplayName("durations where a harder metal picks faster are reconciled rather than kept")
  void clampsIncoherentDurations() {
    final PickDurations requested = new PickDurations(160, 100, 60, 40);

    assertEquals(
        requested.clamped(), LockConfig.DEFAULT.withPickDurations(requested).pickDurations());
  }

  @Test
  @DisplayName("no durations at all fall back to the shipped defaults")
  void fallsBackToDefaultDurations() {
    assertEquals(PickDurations.DEFAULT, LockConfig.DEFAULT.withPickDurations(null).pickDurations());
  }

  @ParameterizedTest
  @MethodSource("changes")
  @DisplayName("changing one lock option leaves every other lock option exactly as it was")
  void eachChangeTouchesNothingElse(final String option, final UnaryOperator<LockConfig> change) {
    final LockConfig changed = change.apply(FIDDLED);

    assertNotEquals(FIDDLED, changed, option + " should have changed something");
    assertEquals(FIDDLED, undo(changed), option + " changed more than the option it names");
  }

  private static Stream<Arguments> changes() {
    return Stream.of(
        change("keyringCapacity", locks -> locks.withKeyringCapacity(20)),
        change("locksEnabled", locks -> locks.withLocksEnabled(false)),
        change("lockpickingEnabled", locks -> locks.withLockpickingEnabled(false)),
        change("dropLockOnBreak", locks -> locks.withDropLockOnBreak(false)),
        change("pickDurations", locks -> locks.withPickDurations(new PickDurations(5, 10, 15, 20))),
        change("pickBreakChance", locks -> locks.withPickBreakChance(0.1f)));
  }

  private static Arguments change(final String option, final UnaryOperator<LockConfig> change) {
    return arguments(option, change);
  }

  private static LockConfig undo(final LockConfig changed) {
    return changed
        .withKeyringCapacity(FIDDLED.keyringCapacity())
        .withLocksEnabled(FIDDLED.locksEnabled())
        .withLockpickingEnabled(FIDDLED.lockpickingEnabled())
        .withDropLockOnBreak(FIDDLED.dropLockOnBreak())
        .withPickDurations(FIDDLED.pickDurations())
        .withPickBreakChance(FIDDLED.pickBreakChance());
  }
}
