package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;

class MintReservoirTest {

  @Test
  void isAPoolOfLavaWithDividers() {
    final Template t = MintReservoir.build("a");
    assertEquals("minecraft:lava", t.get(2, 2, 2));
    assertEquals("minecraft:polished_blackstone_bricks", t.get(4, 2, 2));
    assertEquals("minecraft:lava", t.get(4, 2, 9));
    assertEquals("minecraft:air", t.get(2, 4, 2));
  }
}
