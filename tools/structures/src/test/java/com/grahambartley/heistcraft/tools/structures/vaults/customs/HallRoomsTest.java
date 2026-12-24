package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;

class HallRoomsTest {

  private final CustomsPalette p = CustomsPalette.GROUPS.get("temperate");
  private final Template t = new Template("x", 31, 22, 21);

  @Test
  void theInspectionFloorPostsTideNotices() {
    HallRooms.inspectionFloor(t, p, "a");
    assertEquals("minecraft:oak_wall_sign[facing=west,waterlogged=false]", t.get(18, 5, 12));
    assertEquals(11, t.loreKeys().size());
  }

  @Test
  void theHarbourOfficeHasADeskAndACoatStand() {
    HallRooms.harbourOffice(t, p, "b");
    assertEquals("minecraft:candle[candles=2,lit=true]", t.get(7, 4, 14));
    assertEquals(1, t.entities().size());
    assertTrue(t.get(4, 6, 16).startsWith("minecraft:black_wall_banner"));
  }

  @Test
  void theSeizedCageIsBarredAndLocked() {
    HallRooms.seizedCage(t, p);
    assertEquals("minecraft:iron_bars", t.get(22, 6, 14));
    assertTrue(t.get(22, 3, 15).startsWith("minecraft:oak_door["));
  }

  @Test
  void theNetStoreAndBondedStoreHaveRacks() {
    HallRooms.netStore(t, p);
    HallRooms.bondedStore(t, p, "a");
    assertEquals("minecraft:cobweb", t.get(4, 6, 6));
    assertEquals("minecraft:oak_log[axis=y]", t.get(21, 3, 4));
  }

  @Test
  void theHarbourOfficeHasItsOwnCeiling() {
    HallRooms.harbourOffice(t, p, "a");
    for (int x = 4; x <= 8; x++) {
      for (int z = 9; z <= 16; z++) {
        assertEquals("minecraft:oak_planks", t.get(x, 9, z));
      }
    }
  }
}
