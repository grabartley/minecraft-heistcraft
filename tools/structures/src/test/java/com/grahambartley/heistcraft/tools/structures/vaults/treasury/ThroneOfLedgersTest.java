package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ThroneOfLedgersTest {

  @ParameterizedTest
  @CsvSource({
    "16, 12, 30, 'minecraft:polished_blackstone_stairs[facing=south,half=bottom]'",
    "16, 17, 31, minecraft:gilded_blackstone",
    "15, 14, 31, minecraft:chiseled_polished_blackstone",
    "12, 13, 30, minecraft:gilded_blackstone",
    "14, 12, 29, heistcraft:ledger_stack[facing=north]",
    "15, 13, 30, heistcraft:ledger_stack[facing=north]",
    "19, 10, 31, heistcraft:coin_tray[facing=north]"
  })
  void raisesAThroneFlankedByLedgers(final int x, final int y, final int z, final String state) {
    final Template t = new Template("test", 33, 22, 33);
    ThroneOfLedgers.build(t);
    assertEquals(state, t.get(x, y, z));
  }
}
