package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class LockMetalTest {

  @ParameterizedTest
  @CsvSource({
    "GOLD,gold_lock,gold_key",
    "COPPER,copper_lock,copper_key",
    "IRON,iron_lock,iron_key",
    "DIAMOND,diamond_lock,diamond_key",
    "NETHERITE,netherite_lock,netherite_key"
  })
  @DisplayName("a metal names its own lock and key")
  void namesItsItems(final LockMetal metal, final String lock, final String key) {
    assertEquals(lock, metal.lockName());
    assertEquals(key, metal.keyName());
  }

  @Test
  @DisplayName("the metals run from softest to hardest")
  void runsFromSoftestToHardest() {
    assertEquals(
        List.of(
            LockMetal.GOLD,
            LockMetal.COPPER,
            LockMetal.IRON,
            LockMetal.DIAMOND,
            LockMetal.NETHERITE),
        LockMetal.softestFirst());
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("every metal is found again by its own name")
  void isFoundByName(final LockMetal metal) {
    assertEquals(metal, LockMetal.named(metal.metal()).orElseThrow());
  }

  @Test
  @DisplayName("an unknown metal is not found")
  void refusesAnUnknownName() {
    assertTrue(LockMetal.named("cardboard").isEmpty());
  }
}
