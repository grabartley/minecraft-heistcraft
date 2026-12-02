package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class TreasuryLayoutTest {

  static Stream<Arguments> constants() {
    return Stream.of(
        Arguments.of(TreasuryLayout.SHELL, "heistcraft:reinforced_blackstone"),
        Arguments.of(TreasuryLayout.CHAIN, "minecraft:chain[axis=y]"),
        Arguments.of(TreasuryLayout.HANGING_LANTERN, "minecraft:soul_lantern[hanging=true]"),
        Arguments.of(TreasuryLayout.POOL, "heistcraft:vault/black_treasury/"),
        Arguments.of(TreasuryLayout.RUIN, "heistcraft:vault/scorched_blackstone"));
  }

  @ParameterizedTest
  @MethodSource("constants")
  void namesTheSharedStatesAndPools(final String actual, final String expected) {
    assertEquals(expected, actual);
  }
}
