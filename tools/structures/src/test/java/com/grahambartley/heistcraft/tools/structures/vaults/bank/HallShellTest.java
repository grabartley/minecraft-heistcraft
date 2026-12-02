package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;

class HallShellTest {

  @Test
  void checkersTheFloorAndRingsTheWalls() {
    final Template t = new Template("x", 35, 26, 31);
    final BankPalette p = BankPalette.BIOMES.get("plains");
    HallShell.build(t, p);
    assertEquals("minecraft:smooth_quartz", t.get(5, 2, 6));
    assertEquals("minecraft:polished_andesite", t.get(5, 2, 5));
    assertEquals("minecraft:yellow_terracotta", t.get(9, 8, HallShell.Z0));
    assertEquals("minecraft:glass_pane", t.get(10, 8, HallShell.Z0));
    assertEquals("minecraft:quartz_pillar", t.get(HallShell.X0, 5, HallShell.Z0));
  }
}
