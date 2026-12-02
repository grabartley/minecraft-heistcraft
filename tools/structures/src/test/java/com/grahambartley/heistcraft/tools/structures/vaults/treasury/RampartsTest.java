package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grahambartley.heistcraft.tools.structures.template.Exemption;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RampartsTest {

  @Test
  void railsDefaultToABlackstoneWallAndAreExempt() {
    final Template t = new Template("test", 3, 3, 3);
    Ramparts.rail(t, 1, 1, 1);
    assertEquals("minecraft:blackstone_wall", t.get(1, 1, 1));
    assertEquals(
        new Exemption(new Pos(1, 1, 1), "BARRIER_NO_REASON", Ramparts.REASON),
        t.exemptions().get(0));
  }

  @Test
  void aRailOutsideTheTemplateIsStillExempt() {
    final Template t = new Template("test", 3, 3, 3);
    Ramparts.rail(t, 5, 1, 1);
    assertEquals(0, t.cells().size());
    assertEquals(1, t.exemptions().size());
  }

  @ParameterizedTest
  @CsvSource({"0, 0, true", "1, 0, false", "2, 0, true", "0, 2, true", "0, 1, false", "4, 4, true"})
  void battlementsStandOnEveryOtherEdgeCell(final int x, final int z, final boolean wall) {
    final Template t = new Template("test", 5, 2, 5);
    Ramparts.battlements(t, 0, 4, 0, 4, 1);
    if (wall) {
      assertEquals("minecraft:polished_blackstone_brick_wall", t.get(x, 1, z));
    } else {
      assertNull(t.get(x, 1, z));
    }
  }
}
