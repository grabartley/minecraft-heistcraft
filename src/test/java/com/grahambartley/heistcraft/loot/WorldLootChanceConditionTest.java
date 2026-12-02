package com.grahambartley.heistcraft.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.LootConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class WorldLootChanceConditionTest {

  @ParameterizedTest
  @CsvSource({
    "true,100,0.2,0.2",
    "true,0,0.2,0.0",
    "true,50,0.2,0.1",
    "true,500,0.2,1.0",
    "false,100,0.2,0.0",
    "false,500,0.2,0.0"
  })
  @DisplayName("the weight scales a chest's chance, and off means never")
  void scalesTheChance(
      final boolean enabled, final int weight, final float chance, final float expected) {
    assertEquals(
        expected,
        WorldLootChanceCondition.chanceUnder(new LootConfig(enabled, weight, true, true), chance),
        0.0001f);
  }
}
