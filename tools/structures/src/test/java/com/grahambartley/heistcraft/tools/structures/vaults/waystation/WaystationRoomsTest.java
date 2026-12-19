package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Jigsaw;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class WaystationRoomsTest {

  private static final String PATH = "vault_rooms/waystation/end/";

  private static Template room(final String name) {
    return WaystationRooms.build(PATH + name, name);
  }

  private static Map<String, Long> kinds(final Template t) {
    return t.fixtures().stream()
        .collect(Collectors.groupingBy(Fixture::kind, Collectors.counting()));
  }

  @ParameterizedTest
  @ValueSource(strings = {"store_room", "guard_room", "assay_office"})
  void matchesTheVaultRoomSizeAndJigsaw(final String name) {
    final Template t = room(name);
    final Template vault = WaystationRooms.jacketedVault(PATH + "vault_room_a", "a");
    assertEquals(PATH + name, t.path());
    assertEquals(
        List.of(vault.sizeX(), vault.sizeY(), vault.sizeZ()),
        List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
    final Jigsaw door = t.jigsaws().getFirst();
    assertEquals(1, t.jigsaws().size());
    assertEquals(vault.jigsaws().getFirst().pos(), door.pos());
    assertEquals("west", door.facing());
    assertEquals("waystation_room", door.name());
  }

  @ParameterizedTest
  @ValueSource(strings = {"store_room", "guard_room", "assay_office"})
  void opensAnArchwayWhereTheVaultDoorWouldStand(final String name) {
    final Template t = room(name);
    for (final int z : new int[] {6, 7}) {
      for (int y = 3; y <= 5; y++) {
        assertEquals("minecraft:air", t.get(0, y, z));
        assertEquals("minecraft:air", t.get(1, y, z));
      }
    }
    assertEquals("minecraft:stone_bricks", t.get(0, 6, 6));
  }

  @ParameterizedTest
  @CsvSource({
    "store_room, 3, 2, 2",
    "guard_room, 2, 3, 2",
    "assay_office, 2, 2, 2",
  })
  void marksBoxSpotsPostsAndTwoRoutesForOnePatrol(
      final String name, final long boxes, final long posts, final long patrolRoutes) {
    final Map<String, Long> kinds = kinds(room(name));
    assertEquals(boxes, kinds.get("box_ordinary"));
    final long marked =
        kinds.entrySet().stream()
            .filter(kind -> kind.getKey().endsWith("_post"))
            .mapToLong(Map.Entry::getValue)
            .sum();
    assertEquals(posts, marked);
    assertEquals(patrolRoutes * 2, kinds.get("route"));
    assertEquals(1L, kinds.get("lamp"));
  }

  @Test
  void stringsATripwireAcrossTheStoreRoomAndTheOffice() {
    assertEquals(
        "minecraft:tripwire_hook[attached=true,facing=south,powered=false]",
        room("store_room").get(10, 3, 2));
    assertTrue(room("store_room").get(10, 3, 5).startsWith("minecraft:tripwire["));
    assertTrue(room("assay_office").get(4, 3, 8).startsWith("minecraft:tripwire["));
  }

  @Test
  void hangsAnAlarmBellWithAPullInTheGuardRoom() {
    final Map<String, Long> kinds = kinds(room("guard_room"));
    assertEquals(1L, kinds.get("bell"));
    assertEquals(1L, kinds.get("bell_pull"));
    assertTrue(room("guard_room").fixtures().contains(Fixture.at("bell", new Pos(13, 6, 11))));
  }

  @Test
  void refusesARoomItDoesNotKnow() {
    assertThrows(IllegalArgumentException.class, () -> room("ballroom"));
  }
}
