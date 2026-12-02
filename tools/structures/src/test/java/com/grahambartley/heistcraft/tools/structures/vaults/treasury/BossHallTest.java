package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BossHallTest {

  @ParameterizedTest
  @CsvSource({
    "1, 9, 7, minecraft:polished_basalt[axis=y]",
    "1, 20, 7, minecraft:gilded_blackstone",
    "31, 20, 25, minecraft:gilded_blackstone",
    "1, 10, 9, minecraft:polished_blackstone_slab[type=top]",
    "1, 9, 9, heistcraft:coin_tray[facing=east]",
    "31, 9, 21, heistcraft:ledger_stack[facing=west]"
  })
  void linesBothWallsWithPilastersAndRacks(
      final int x, final int y, final int z, final String state) {
    final Template t = new Template("test", 33, 22, 33);
    BossHall.walls(t, 33, 22);
    assertEquals(state, t.get(x, y, z));
  }

  @ParameterizedTest
  @CsvSource({
    "6, 9, 1, minecraft:polished_blackstone_slab[type=top]",
    "6, 10, 1, heistcraft:coin_tray[facing=south]",
    "7, 10, 1, heistcraft:ledger_stack[facing=south]",
    "6, 9, 2, 'minecraft:polished_blackstone_stairs[facing=south,half=bottom]'",
    "7, 9, 2, ",
    "26, 10, 1, heistcraft:ledger_stack[facing=south]"
  })
  void setsOutTwoAuditBenches(final int x, final int y, final int z, final String state) {
    final Template t = new Template("test", 33, 22, 33);
    BossHall.auditBenches(t);
    assertEquals(state, t.get(x, y, z));
  }
}
