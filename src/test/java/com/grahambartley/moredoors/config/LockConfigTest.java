package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

  @Test
  @DisplayName("changing the keyring capacity leaves the other lock options alone")
  void changesOnlyTheCapacity() {
    assertOnlyChange(FIDDLED.withKeyringCapacity(20), FIDDLED, 20, FIDDLED.pickBreakChance());
  }

  @Test
  @DisplayName("switching the lock system off leaves every other lock option untouched")
  void changesOnlyTheMasterToggle() {
    final LockConfig config = FIDDLED.withLocksEnabled(false);

    assertEquals(false, config.locksEnabled());
    assertOnlyChange(config, FIDDLED, FIDDLED.keyringCapacity(), FIDDLED.pickBreakChance());
    assertEquals(true, config.lockpickingEnabled());
    assertEquals(true, config.dropLockOnBreak());
  }

  @Test
  @DisplayName("switching lockpicking off leaves every other lock option untouched")
  void changesOnlyTheLockpickingToggle() {
    final LockConfig config = FIDDLED.withLockpickingEnabled(false);

    assertEquals(false, config.lockpickingEnabled());
    assertEquals(true, config.locksEnabled());
    assertEquals(true, config.dropLockOnBreak());
    assertOnlyChange(config, FIDDLED, FIDDLED.keyringCapacity(), FIDDLED.pickBreakChance());
  }

  @Test
  @DisplayName("switching lock dropping off leaves every other lock option untouched")
  void changesOnlyTheDropToggle() {
    final LockConfig config = FIDDLED.withDropLockOnBreak(false);

    assertEquals(false, config.dropLockOnBreak());
    assertEquals(true, config.locksEnabled());
    assertEquals(true, config.lockpickingEnabled());
    assertOnlyChange(config, FIDDLED, FIDDLED.keyringCapacity(), FIDDLED.pickBreakChance());
  }

  @Test
  @DisplayName("changing the pick durations leaves every other lock option untouched")
  void changesOnlyTheDurations() {
    final PickDurations replaced = new PickDurations(5, 10, 15, 20);
    final LockConfig config = FIDDLED.withPickDurations(replaced);

    assertEquals(replaced, config.pickDurations());
    assertEquals(FIDDLED.keyringCapacity(), config.keyringCapacity());
    assertEquals(FIDDLED.pickBreakChance(), config.pickBreakChance());
    assertEquals(FIDDLED.locksEnabled(), config.locksEnabled());
    assertEquals(FIDDLED.lockpickingEnabled(), config.lockpickingEnabled());
    assertEquals(FIDDLED.dropLockOnBreak(), config.dropLockOnBreak());
  }

  @Test
  @DisplayName("changing the break chance leaves every other lock option untouched")
  void changesOnlyTheBreakChance() {
    assertOnlyChange(FIDDLED.withPickBreakChance(0.1f), FIDDLED, FIDDLED.keyringCapacity(), 0.1f);
  }

  private static void assertOnlyChange(
      final LockConfig config,
      final LockConfig original,
      final int expectedCapacity,
      final float expectedBreakChance) {
    assertEquals(expectedCapacity, config.keyringCapacity());
    assertEquals(expectedBreakChance, config.pickBreakChance());
    assertEquals(original.pickDurations(), config.pickDurations());
  }
}
