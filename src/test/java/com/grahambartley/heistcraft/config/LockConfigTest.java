package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LockConfigTest {

  private static final PickingConfig PICKING =
      new PickingConfig(new PickDurations(10, 20, 30, 40), false);

  @ParameterizedTest(name = "locks {0}, lockpicking {1}")
  @CsvSource({"true,true", "true,false", "false,true", "false,false"})
  @DisplayName("always on turns on locks and lockpicking and keeps everything else")
  void alwaysOn(final boolean locks, final boolean lockpicking) {
    assertEquals(
        new LockConfig(true, true, 9, false, PICKING),
        new LockConfig(locks, lockpicking, 9, false, PICKING).alwaysOn());
  }

  @ParameterizedTest(name = "locks {0}, lockpicking {1}")
  @CsvSource({"true,true", "true,false", "false,true", "false,false"})
  @DisplayName("switched off turns off locks and keeps everything else")
  void switchedOff(final boolean locks, final boolean lockpicking) {
    assertEquals(
        new LockConfig(false, lockpicking, 9, false, PICKING),
        new LockConfig(locks, lockpicking, 9, false, PICKING).switchedOff());
  }
}
