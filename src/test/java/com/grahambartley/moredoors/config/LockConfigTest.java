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
    assertEquals(LockConfig.DEFAULT_KEYRING_CAPACITY, LockConfig.DEFAULT.keyringCapacity());
  }

  @ParameterizedTest
  @CsvSource({"true,true", "true,false", "false,true", "false,false"})
  @DisplayName("lockpicking is configured independently of locks")
  void settingsAreIndependent(final boolean locks, final boolean lockpicking) {
    final LockConfig config =
        new LockConfig(locks, lockpicking, LockConfig.DEFAULT_KEYRING_CAPACITY);

    assertEquals(locks, config.locksEnabled());
    assertEquals(lockpicking, config.lockpickingEnabled());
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
    final LockConfig config = new LockConfig(false, false, 4).withKeyringCapacity(20);

    assertEquals(false, config.locksEnabled());
    assertEquals(false, config.lockpickingEnabled());
    assertEquals(20, config.keyringCapacity());
  }
}
