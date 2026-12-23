package com.grahambartley.heistcraft.tools.structures.decor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.structures.template.Exemption;
import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;

class VaultFixturesTest {

  private final Template t = new Template("vault/test/piece", 6, 6, 6);

  @Test
  void fixturePlacersSetTheirBlockAndRecordAFixture() {
    VaultFixtures.marker(t, 0, 0, 0, "entrance");
    VaultFixtures.seed(t, 1, 0, 0, "east", "iron", 2, 3);
    VaultFixtures.sideDoor(t, 2, 0, 0, "north");
    VaultFixtures.box(t, 3, 0, 0, "south", "bonus");
    VaultFixtures.bell(t, 4, 0, 0);
    VaultFixtures.shutter(t, 5, 0, 0, "west");
    assertEquals(
        List.of("entrance", "door_seed", "side_door", "box_bonus", "bell", "shutter"),
        t.fixtures().stream().map(Fixture::kind).toList());
    assertEquals(
        "heistcraft:sealed_door_seed[facing=east,height=3,metal=iron,width=2]", t.get(1, 0, 0));
    assertEquals("minecraft:bell[attachment=ceiling,facing=north]", t.get(4, 0, 0));
  }

  @Test
  void aCrewBoxHasAKeyholeThreeBlocksToEachSide() {
    final Template room = roomWithBackWall();
    VaultFixtures.crewBox(room, 4, 1, 1, "south");
    assertEquals("heistcraft:deposit_box[facing=south,kind=crew,lock=twin]", room.get(4, 1, 1));
    assertEquals("heistcraft:twin_keyhole[facing=south]", room.get(1, 2, 1));
    assertEquals("heistcraft:twin_keyhole[facing=south]", room.get(7, 2, 1));
    assertEquals(
        List.of("crew_box", "twin_keyhole", "twin_keyhole"),
        room.fixtures().stream().map(Fixture::kind).toList());
  }

  @Test
  void aCrewBoxNeedsClearSpaceAndAWallBehindItsKeyholes() {
    final Template blocked = roomWithBackWall();
    blocked.set(7, 2, 1, "minecraft:stone");
    assertThrows(
        IllegalStateException.class, () -> VaultFixtures.crewBox(blocked, 4, 1, 1, "south"));
    final Template open = roomWithBackWall();
    open.set(1, 2, 0, "minecraft:air");
    assertThrows(IllegalStateException.class, () -> VaultFixtures.crewBox(open, 4, 1, 1, "south"));
  }

  private static Template roomWithBackWall() {
    final Template room = new Template("vault/test/room", 9, 4, 4);
    room.fill(0, 0, 0, 8, 3, 3, "minecraft:air");
    room.fill(0, 0, 0, 8, 3, 0, "minecraft:stone");
    return room;
  }

  @Test
  void onlyAHighLampIsExemptFromReach() {
    VaultFixtures.lamp(t, 0, 0, 0);
    VaultFixtures.highLamp(t, 1, 0, 0);
    assertEquals(
        List.of(new Exemption(new Pos(1, 0, 0), "REACH", VaultFixtures.HIGH_LAMP_REASON)),
        t.exemptions());
  }

  @Test
  void bellPullRunsRopeUpAndChainAcrossToTheBell() {
    VaultFixtures.bellPull(t, new Pos(3, 4, 1), 1, 1, 1, "east");
    assertEquals("heistcraft:vault_bell_pull[cut=false,facing=east]", t.get(1, 1, 1));
    for (int y = 2; y < 5; y++) {
      assertEquals("heistcraft:vault_bell_rope[facing=east]", t.get(1, y, 1));
    }
    assertEquals("minecraft:chain[axis=x]", t.get(1, 5, 1));
    assertEquals("minecraft:chain[axis=x]", t.get(2, 5, 1));
    assertNull(t.get(3, 5, 1));
  }

  @Test
  void bellPullRunsChainAlongZBackwards() {
    VaultFixtures.bellPull(t, new Pos(1, 1, 0), 1, 0, 3, "north", 2);
    assertEquals("minecraft:chain[axis=z]", t.get(1, 2, 3));
    assertEquals("minecraft:chain[axis=z]", t.get(1, 2, 1));
    assertNull(t.get(1, 2, 0));
  }
}
