package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LockConfigTest {

  @Test
  @DisplayName("locks and lockpicking are both on by default, with room on a ring for a dozen keys")
  void documentedDefaults() {
    assertTrue(LockConfig.DEFAULT.locksEnabled());
    assertTrue(LockConfig.DEFAULT.lockpickingEnabled());
    assertTrue(LockConfig.DEFAULT.dropLockOnBreak());
    assertEquals(LockConfig.DEFAULT_KEYRING_CAPACITY, LockConfig.DEFAULT.keyringCapacity());
  }

  @ParameterizedTest
  @CsvSource({
    "true,true,true",
    "true,false,true",
    "false,true,false",
    "false,false,true",
    "true,true,false"
  })
  @DisplayName("every lock option is configured independently of the others")
  void settingsAreIndependent(
      final boolean locks, final boolean lockpicking, final boolean dropping) {
    final LockConfig config =
        new LockConfig(locks, lockpicking, LockConfig.DEFAULT_KEYRING_CAPACITY, dropping);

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

  @Test
  @DisplayName("changing the keyring capacity leaves the other lock options alone")
  void changesOnlyTheCapacity() {
    final LockConfig config = new LockConfig(false, false, 4, false).withKeyringCapacity(20);

    assertEquals(false, config.locksEnabled());
    assertEquals(false, config.lockpickingEnabled());
    assertEquals(false, config.dropLockOnBreak());
    assertEquals(20, config.keyringCapacity());
  }

  @Test
  @DisplayName("switching the lock system off leaves every other lock option untouched")
  void changesOnlyTheMasterToggle() {
    final LockConfig config = new LockConfig(true, true, 9, true).withLocksEnabled(false);

    assertEquals(false, config.locksEnabled());
    assertEquals(true, config.lockpickingEnabled());
    assertEquals(true, config.dropLockOnBreak());
    assertEquals(9, config.keyringCapacity());
  }

  @Test
  @DisplayName("switching lockpicking off leaves every other lock option untouched")
  void changesOnlyTheLockpickingToggle() {
    final LockConfig config = new LockConfig(true, true, 9, true).withLockpickingEnabled(false);

    assertEquals(true, config.locksEnabled());
    assertEquals(false, config.lockpickingEnabled());
    assertEquals(true, config.dropLockOnBreak());
    assertEquals(9, config.keyringCapacity());
  }

  @Test
  @DisplayName("switching lock dropping off leaves every other lock option untouched")
  void changesOnlyTheDropToggle() {
    final LockConfig config = new LockConfig(true, true, 9, true).withDropLockOnBreak(false);

    assertEquals(true, config.locksEnabled());
    assertEquals(true, config.lockpickingEnabled());
    assertEquals(false, config.dropLockOnBreak());
    assertEquals(9, config.keyringCapacity());
  }
}
