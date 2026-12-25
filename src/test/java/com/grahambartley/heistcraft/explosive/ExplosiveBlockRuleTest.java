package com.grahambartley.heistcraft.explosive;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.config.GunConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ExplosiveBlockRuleTest {

  @ParameterizedTest(name = "vault proof {0}, warded {1}, break {2}, break in ward {3} -> {4}")
  @CsvSource({
    "true,false,true,true,false",
    "true,true,true,true,false",
    "false,false,true,false,true",
    "false,true,true,false,false",
    "false,true,true,true,true",
    "false,false,false,true,false",
    "false,true,false,true,true",
    "false,false,false,false,false",
    "false,true,false,false,false"
  })
  @DisplayName("a blast never breaks the vault and otherwise follows the setting for where it is")
  void breaks(
      final boolean vaultProof,
      final boolean warded,
      final boolean breakBlocks,
      final boolean breakInWard,
      final boolean expected) {
    assertEquals(
        expected,
        ExplosiveBlockRule.breaks(
            vaultProof,
            warded,
            with(
                    GunConfig.EXPLOSIVES_BREAK_BLOCKS,
                    breakBlocks,
                    GunConfig.EXPLOSIVES_BREAK_BLOCKS_IN_WARD,
                    breakInWard)
                .guns()));
  }

  @ParameterizedTest(name = "warded {0} -> {1}")
  @CsvSource({"false,true", "true,false"})
  @DisplayName("by default a blast breaks blocks outside a ward and nothing inside one")
  void defaults(final boolean warded, final boolean expected) {
    assertEquals(expected, ExplosiveBlockRule.breaks(false, warded, GunConfig.DEFAULT));
  }
}
