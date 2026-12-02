package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TreasuryStoneTest {

  @ParameterizedTest
  @CsvSource({
    "0, 0, 0, minecraft:cracked_polished_blackstone_bricks",
    "-1, 0, 0, minecraft:cracked_polished_blackstone_bricks",
    "-3, 2, -5, minecraft:cracked_polished_blackstone_bricks",
    "0, 5, 0, minecraft:blackstone",
    "0, 2, 0, minecraft:polished_blackstone",
    "0, 18, 0, minecraft:gilded_blackstone",
    "1, 0, 0, minecraft:polished_blackstone_bricks",
    "30, 80, 30, minecraft:polished_blackstone_bricks"
  })
  void picksTheStoneForEachCell(final int x, final int y, final int z, final String stone) {
    assertEquals(stone, TreasuryStone.at(x, y, z));
  }

  @ParameterizedTest
  @CsvSource({"0, 5, 0, minecraft:blackstone", "0, 2, 0, minecraft:polished_blackstone"})
  void paintsEachCellWithItsOwnStone(final int x, final int y, final int z, final String stone) {
    final Template t = new Template("test", 4, 20, 4);
    TreasuryStone.paint(t, List.of(new Pos(x, y, z)));
    assertEquals(stone, t.get(x, y, z));
  }

  @ParameterizedTest
  @CsvSource({"0, 5, 0, true", "-1, 5, 0, false", "0, 30, 0, false"})
  void putsStoneOnlyInsideTheTemplate(final int x, final int y, final int z, final boolean placed) {
    final Template t = new Template("test", 4, 20, 4);
    TreasuryStone.put(t, x, y, z);
    assertEquals(placed ? 1 : 0, t.cells().size());
  }
}
