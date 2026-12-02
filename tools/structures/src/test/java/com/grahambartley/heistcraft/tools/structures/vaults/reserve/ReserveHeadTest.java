package com.grahambartley.heistcraft.tools.structures.vaults.reserve;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.grahambartley.heistcraft.tools.structures.template.Exemption;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;

class ReserveHeadTest {

  @Test
  void dropsAJigsawDownTheShaft() {
    final Template t = ReserveHead.build("a");
    assertEquals("minecraft:jigsaw[orientation=down_north]", t.get(7, 0, 7));
    assertEquals("heistcraft:vault/deep_reserve/shaft_upper", t.jigsaws().get(0).pool());
  }

  @Test
  void exemptsBothRidgeEnds() {
    final Template t = ReserveHead.build("a");
    assertEquals(
        new Exemption(new Pos(13, 11, 7), "OVERHANG", ReserveHead.OVERHANG_REASON),
        t.exemptions().get(t.exemptions().size() - 1));
  }

  @Test
  void variantBOpensTheLoft() {
    assertEquals("minecraft:air", ReserveHead.build("b").get(5, 8, 4));
    assertNotEquals("minecraft:air", ReserveHead.build("a").get(5, 8, 4));
  }

  @Test
  void keepsTheLedgerOnALecternAndAnEvacuationNotice() {
    final Template t = ReserveHead.build("a");
    assertEquals(ReserveHead.NOTE, t.blockData().get(new Pos(11, 1, 8)).get("Book"));
    assertEquals(4, t.loreKeys().size());
  }
}
