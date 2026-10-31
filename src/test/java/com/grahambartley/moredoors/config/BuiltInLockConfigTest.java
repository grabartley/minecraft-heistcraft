package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.lock.LockMetal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
  }

  @Test
  @DisplayName("each change leaves the other settings alone")
  void withersKeepTheRest() {
    assertEquals(
        new BuiltInLockConfig(false, LockMetal.IRON, LockMetal.NETHERITE, LockMetal.IRON, false),
        DEFAULT.withBuiltInLocksEnabled(false));
    assertEquals(
        new BuiltInLockConfig(true, LockMetal.GOLD, LockMetal.NETHERITE, LockMetal.IRON, false),
        DEFAULT.withVaultDoorMetal(LockMetal.GOLD));
    assertEquals(
        new BuiltInLockConfig(true, LockMetal.IRON, LockMetal.GOLD, LockMetal.IRON, false),
        DEFAULT.withNetheriteDoorMetal(LockMetal.GOLD));
    assertEquals(
        new BuiltInLockConfig(true, LockMetal.IRON, LockMetal.NETHERITE, LockMetal.GOLD, false),
        DEFAULT.withVaultHatchMetal(LockMetal.GOLD));
    assertEquals(
        new BuiltInLockConfig(true, LockMetal.IRON, LockMetal.NETHERITE, LockMetal.IRON, true),
        DEFAULT.withBuiltInStartsLocked(true));
  }
}
