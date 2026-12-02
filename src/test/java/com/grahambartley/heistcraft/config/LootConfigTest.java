package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LootConfigTest {

  @Test
  @DisplayName("world loot is on at its usual rate by default")
  void documentedDefaults() {
    assertTrue(LootConfig.DEFAULT.worldLootEnabled());
    assertEquals(100, LootConfig.DEFAULT.worldLootWeight());
    assertTrue(LootConfig.DEFAULT.lockLootEnabled());
    assertTrue(LootConfig.DEFAULT.pickLootEnabled());
  }

  @ParameterizedTest
  @CsvSource({"-1,0", "0,0", "500,500", "501,500"})
  @DisplayName("a weight outside the supported range is pulled back into it")
  void weightIsClamped(final int requested, final int expected) {
    assertEquals(expected, LootConfig.DEFAULT.withWorldLootWeight(requested).worldLootWeight());
  }

  @Test
  @DisplayName("each change leaves the other settings alone")
  void withersKeepTheRest() {
    assertEquals(
        new LootConfig(false, 100, true, true), LootConfig.DEFAULT.withWorldLootEnabled(false));
    assertEquals(new LootConfig(true, 40, true, true), LootConfig.DEFAULT.withWorldLootWeight(40));
    assertEquals(
        new LootConfig(true, 100, false, true), LootConfig.DEFAULT.withLockLootEnabled(false));
    assertFalse(LootConfig.DEFAULT.withPickLootEnabled(false).pickLootEnabled());
  }
}
