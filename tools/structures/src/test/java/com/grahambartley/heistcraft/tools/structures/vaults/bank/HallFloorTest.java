package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;

class HallFloorTest {

  private final Template t = new Template("x", 35, 26, 31);

  @Test
  void hangsTwoBellsWithPulls() {
    HallFloor.bellsAndLights(t);
    assertEquals(2, t.fixtures().stream().filter(f -> f.kind().equals("bell_pull")).count());
    assertEquals(3, t.exemptions().size());
  }

  @Test
  void opensTheShaftAndStairDown() {
    HallFloor.shafts(t);
    assertEquals(6, t.fixtures().stream().filter(f -> f.kind().equals("cage")).count());
    assertEquals("minecraft:polished_andesite", t.get(BankShafts.OX, 2, BankShafts.OZ));
  }

  @Test
  void marksTheEntranceAndTheWayOut() {
    HallFloor.markers(t);
    assertEquals(new Pos(17, 3, 22), t.fixtures().get(t.fixtures().size() - 1).pos());
  }

  @Test
  void theLobbyHasRailsAndTheRoofHatchALadder() {
    HallFloor.lobby(t, BankPalette.BIOMES.get("plains"));
    HallFloor.roofHatch(t, BankPalette.BIOMES.get("plains"));
    assertEquals("minecraft:dark_oak_fence", t.get(9, 3, 15));
    assertEquals("minecraft:iron_trapdoor[facing=east,half=bottom,open=false]", t.get(29, 16, 21));
    assertEquals(HallFloor.LEDGER, t.blockData().get(new Pos(19, 3, 11)).get("Book"));
  }
}
