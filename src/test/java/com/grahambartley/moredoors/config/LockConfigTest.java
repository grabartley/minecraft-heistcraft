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
          .withPicking(picking -> picking.withDurations(new PickDurations(20, 30, 40, 50)))
          .withPicking(picking -> picking.withBreakChance(0.75f));

  @Test
  @DisplayName("locks and lockpicking are both on by default, with room on a ring for a dozen keys")
  void documentedDefaults() {
    assertTrue(LockConfig.DEFAULT.locksEnabled());
    assertTrue(LockConfig.DEFAULT.lockpickingEnabled());
    assertTrue(LockConfig.DEFAULT.dropLockOnBreak());
    assertEquals(LockConfig.DEFAULT_KEYRING_CAPACITY, LockConfig.DEFAULT.keyringCapacity());
    assertEquals(PickDurations.DEFAULT, LockConfig.DEFAULT.picking().durations());
    assertEquals(PickingConfig.DEFAULT_BREAK_CHANCE, LockConfig.DEFAULT.picking().breakChance());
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
        change(
            "pickDurations",
            locks ->
                locks.withPicking(locks.picking().withDurations(new PickDurations(5, 10, 15, 20)))),
        change(
            "pickBreakChance", locks -> locks.withPicking(locks.picking().withBreakChance(0.1f))),
        change(
            "minigameEnabled",
            locks -> locks.withPicking(locks.picking().withMinigameEnabled(false))));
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
        .withPicking(picking -> picking.withDurations(FIDDLED.picking().durations()))
        .withPicking(picking -> picking.withBreakChance(FIDDLED.picking().breakChance()))
        .withPicking(picking -> picking.withMinigameEnabled(FIDDLED.picking().minigameEnabled()));
  }
}
