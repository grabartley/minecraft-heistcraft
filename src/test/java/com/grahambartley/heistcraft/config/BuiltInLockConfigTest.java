package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.lock.LockMetal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BuiltInLockConfigTest {

  private static final BuiltInLockConfig DEFAULT = BuiltInLockConfig.DEFAULT;

  @Test
  @DisplayName("the defaults are the ones the PRD states")
  void documentedDefaults() {
    assertTrue(DEFAULT.builtInLocksEnabled());
    assertEquals(LockMetal.IRON, DEFAULT.vaultDoorMetal());
    assertEquals(LockMetal.NETHERITE, DEFAULT.netheriteDoorMetal());
    assertEquals(LockMetal.IRON, DEFAULT.vaultHatchMetal());
    assertFalse(DEFAULT.builtInStartsLocked());
    assertEquals(6, DEFAULT.vaultDoorSeconds());
  }

  @Test
  @DisplayName("each change leaves the other settings alone")
  void withersKeepTheRest() {
    assertEquals(
        new BuiltInLockConfig(false, LockMetal.IRON, LockMetal.NETHERITE, LockMetal.IRON, false, 6),
        DEFAULT.withBuiltInLocksEnabled(false));
    assertEquals(
        new BuiltInLockConfig(true, LockMetal.GOLD, LockMetal.NETHERITE, LockMetal.IRON, false, 6),
        DEFAULT.withVaultDoorMetal(LockMetal.GOLD));
    assertEquals(
        new BuiltInLockConfig(true, LockMetal.IRON, LockMetal.GOLD, LockMetal.IRON, false, 6),
        DEFAULT.withNetheriteDoorMetal(LockMetal.GOLD));
    assertEquals(
        new BuiltInLockConfig(true, LockMetal.IRON, LockMetal.NETHERITE, LockMetal.GOLD, false, 6),
        DEFAULT.withVaultHatchMetal(LockMetal.GOLD));
    assertEquals(
        new BuiltInLockConfig(true, LockMetal.IRON, LockMetal.NETHERITE, LockMetal.IRON, true, 6),
        DEFAULT.withBuiltInStartsLocked(true));
    assertEquals(
        new BuiltInLockConfig(true, LockMetal.IRON, LockMetal.NETHERITE, LockMetal.IRON, false, 9),
        DEFAULT.withVaultDoorSeconds(9));
  }

  @ParameterizedTest
  @CsvSource({"1,2", "2,2", "6,6", "20,20", "21,20"})
  @DisplayName("vault door seconds are held to their bounds")
  void vaultDoorSecondsAreClamped(final int given, final int kept) {
    assertEquals(kept, DEFAULT.withVaultDoorSeconds(given).vaultDoorSeconds());
  }
}
