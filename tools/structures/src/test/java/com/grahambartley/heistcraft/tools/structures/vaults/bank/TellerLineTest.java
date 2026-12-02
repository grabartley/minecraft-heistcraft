package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;

class TellerLineTest {

  @Test
  void putsAGrilleAndAClerkAtEachWindow() {
    final Template t = new Template("x", 35, 26, 31);
    TellerLine.build(t, BankPalette.BIOMES.get("plains"));
    for (final int x : TellerLine.WINDOWS) {
      assertEquals("heistcraft:teller_grille[facing=south]", t.get(x, 4, TellerLine.Z));
    }
    assertEquals(4, t.fixtures().stream().filter(f -> f.kind().equals("clerk_post")).count());
    assertEquals("heistcraft:ledger_stack[facing=north]", t.get(13, 4, 13));
  }
}
