package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LootConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class LootOptionsTest {

  private static final HeistCraftConfig CUSTOM =
      HeistCraftConfig.DEFAULT.withLoot(new LootConfig(false, 40, false, true));

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return LootOptions.section().option(id).orElseThrow();
  }

  @ParameterizedTest
  @CsvSource({
    "loot.worldLootEnabled,false",
    "loot.worldLootWeight,40",
    "loot.lockLootEnabled,false",
    "loot.pickLootEnabled,true"
  })
  @DisplayName("each option reads its own value out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @CsvSource({
    "loot.worldLootEnabled,true",
    "loot.worldLootWeight,0",
    "loot.worldLootWeight,500",
    "loot.lockLootEnabled,true",
    "loot.pickLootEnabled,false"
  })
  @DisplayName("each option writes its own value")
  void writesItsOwnValue(final String id, final String value) {
    OptionWrites.assertWrites(option(id), CUSTOM, value);
  }

  @ParameterizedTest
  @ValueSource(strings = {"-1", "501", "lots"})
  @DisplayName("a weight outside the range is refused")
  void refusesOutOfRange(final String value) {
    assertInstanceOf(
        ConfigChange.Rejected.class, option(LootOptions.WORLD_LOOT_WEIGHT).propose(CUSTOM, value));
  }
}
