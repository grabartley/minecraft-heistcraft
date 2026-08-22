package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LockConfigTest {

  @Test
  @DisplayName("locks and lockpicking are both on by default")
  void documentedDefaults() {
    assertTrue(LockConfig.DEFAULT.locksEnabled());
    assertTrue(LockConfig.DEFAULT.lockpickingEnabled());
  }

  @ParameterizedTest
  @CsvSource({"true,true", "true,false", "false,true", "false,false"})
  @DisplayName("lockpicking is configured independently of locks")
  void settingsAreIndependent(final boolean locks, final boolean lockpicking) {
    final LockConfig config = new LockConfig(locks, lockpicking);

    assertEquals(locks, config.locksEnabled());
    assertEquals(lockpicking, config.lockpickingEnabled());
  }
}
