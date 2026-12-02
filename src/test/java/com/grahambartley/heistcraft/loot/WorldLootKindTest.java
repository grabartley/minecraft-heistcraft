package com.grahambartley.heistcraft.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.LootConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class WorldLootKindTest {

  @ParameterizedTest
  @CsvSource({
    "LOCK,true,false,true",
    "LOCK,false,true,false",
    "PICK,true,false,false",
    "PICK,false,true,true"
  })
  @DisplayName("each kind answers to its own setting")
  void answersToItsOwnSetting(
      final WorldLootKind kind, final boolean locks, final boolean picks, final boolean expected) {
    assertEquals(expected, kind.isEnabledIn(new LootConfig(true, 100, locks, picks)));
  }
}
