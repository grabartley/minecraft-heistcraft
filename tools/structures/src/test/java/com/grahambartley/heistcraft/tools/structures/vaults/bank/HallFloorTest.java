package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;

class HallFloorTest {

  private final Template t = new Template("x", 35, 26, 31);

  @Test
  void hangsTwoBellsWithPulls() {
    HallFloor.bellsAndLights(t);
    assertEquals(2, t.fixtures().stream().filter(f -> f.kind().equals("bell_pull")).count());
    assertEquals(1, t.exemptions().size());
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
    assertEquals(List.of(new Pos(17, 3, 22)), marked("entrance"));
    assertEquals(List.of(new Pos(BankShafts.OX - 3, 3, BankShafts.OZ + 1)), marked("way_out"));
  }

  @Test
  void theLobbyHasRailsAndTheRoofHatchALadder() {
    HallFloor.lobby(t, BankPalette.BIOMES.get("plains"));
    HallFloor.roofHatch(t, BankPalette.BIOMES.get("plains"));
    assertEquals("minecraft:dark_oak_fence", t.get(9, 3, 15));
    assertEquals("minecraft:iron_trapdoor[facing=east,half=bottom,open=false]", t.get(29, 16, 21));
    assertEquals(HallFloor.LEDGER, t.blockData().get(new Pos(19, 3, 11)).get("Book"));
  }

  @Test
  void marksTheWayInByTheRoofHatch() {
    HallFloor.markers(t);
    assertEquals(List.of(new Pos(28, 3, 20)), marked("roof_hatch_way"));
  }

  private List<Pos> marked(final String kind) {
    return t.fixtures().stream().filter(f -> f.kind().equals(kind)).map(Fixture::pos).toList();
  }

  @Test
  void theBarracksIsInTheStaffKitchen() {
    HallFloor.markers(t);
    assertEquals(List.of(new Pos(6, 3, 7)), marked("barracks"));
  }
}
