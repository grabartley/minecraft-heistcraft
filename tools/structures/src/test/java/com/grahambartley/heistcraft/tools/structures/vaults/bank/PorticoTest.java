package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;

class PorticoTest {

  private final BankPalette p = BankPalette.BIOMES.get("savanna");

  @Test
  void variantAHasAPedimentAndABanner() {
    final Template t = new Template("x", 35, 26, 31);
    Portico.build(t, p, "a");
    assertEquals("minecraft:black_wall_banner[facing=south]", t.get(17, 20, HallShell.Z1 + 5));
  }

  @Test
  void variantBHasAParapetAndASkylight() {
    final Template t = new Template("x", 35, 26, 31);
    Portico.build(t, p, "b");
    assertEquals("minecraft:glass", t.get(17, 17, 12));
    assertEquals(null, t.get(17, 20, HallShell.Z1 + 5));
  }

  @Test
  void theFrontDoorsAreExempt() {
    final Template t = new Template("x", 35, 26, 31);
    Portico.build(t, p, "a");
    assertEquals(2, t.exemptions().size());
    assertTrue(t.get(17, 3, HallShell.Z1).startsWith("minecraft:acacia_door["));
  }
}
