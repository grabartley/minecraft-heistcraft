package com.grahambartley.heistcraft.tools.structures.world;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RoomSocketTest {

  private final RoomSocket socket = new RoomSocket("waystation", "end");

  private static List<Template> rooms(final String socket, final String... names) {
    return Arrays.stream(names)
        .map(name -> room("vault_rooms/a/" + socket + "/" + name, 5, 4, 6))
        .toList();
  }

  private static Template room(final String path, final int x, final int y, final int z) {
    return room(path, x, y, z, 1, 1);
  }

  private static Template room(
      final String path, final int x, final int y, final int z, final int boxes, final int posts) {
    final Template room = new Template(path, x, y, z);
    for (int box = 0; box < boxes; box++) {
      room.addFixture(Fixture.at("box_ordinary", new Pos(1, 1, box + 1)));
    }
    for (int post = 0; post < posts; post++) {
      room.addFixture(Fixture.at("turnkey_post", new Pos(2, 1, post + 1)));
    }
    return room;
  }

  @Test
  void namesItsPoolUnderTheVaultRoomsFolder() {
    assertEquals("heistcraft:vault_rooms/waystation/end", socket.pool());
  }

  @Test
  void keepsEachVariantInsideItsPoolFolder() {
    assertEquals("vault_rooms/waystation/end/store_room", socket.path("store_room"));
  }

  @Test
  void acceptsSocketsOfThreeSameSizedRoomsWithTwoPlacesForTheVault() {
    assertDoesNotThrow(
        () ->
            RoomSocket.check(
                Map.of(
                    "heistcraft:vault_rooms/a/end", rooms("end", "vault_room_a", "b", "c"),
                    "heistcraft:vault_rooms/a/side", rooms("side", "vault_room_a", "b", "c"),
                    "heistcraft:vault/a/hall", List.of(new Template("vault/a/hall", 1, 1, 1)))));
  }

  @Test
  void refusesASocketWithFewerThanThreeRooms() {
    assertThrows(
        IllegalStateException.class,
        () ->
            RoomSocket.check(
                Map.of(
                    "heistcraft:vault_rooms/a/end", rooms("end", "vault_room_a", "b"),
                    "heistcraft:vault_rooms/a/side", rooms("side", "vault_room_a", "b", "c"))));
  }

  @Test
  void refusesRoomsOfDifferentSizesInOneSocket() {
    assertThrows(
        IllegalStateException.class,
        () ->
            RoomSocket.check(
                Map.of(
                    "heistcraft:vault_rooms/a/end",
                    List.of(
                        room("vault_rooms/a/end/vault_room_a", 5, 4, 6),
                        room("vault_rooms/a/end/b", 5, 4, 6),
                        room("vault_rooms/a/end/c", 5, 4, 7)),
                    "heistcraft:vault_rooms/a/side",
                    rooms("side", "vault_room_a", "b", "c"))));
  }

  @Test
  void refusesAGroupWithOnlyOnePlaceForTheVaultRoom() {
    assertThrows(
        IllegalStateException.class,
        () ->
            RoomSocket.check(
                Map.of(
                    "heistcraft:vault_rooms/a/end", rooms("end", "vault_room_a", "b", "c"),
                    "heistcraft:vault_rooms/a/side", rooms("side", "d", "b", "c"))));
  }

  @Test
  void acceptsRoomsThatDifferOnlyInside() {
    final List<Template> end = rooms("end", "vault_room_a", "b", "c");
    end.get(1).set(2, 1, 2, "minecraft:chest");
    assertDoesNotThrow(
        () ->
            RoomSocket.check(
                Map.of(
                    "heistcraft:vault_rooms/a/end",
                    end,
                    "heistcraft:vault_rooms/a/side",
                    rooms("side", "vault_room_a", "b", "c"))));
  }

  @ParameterizedTest
  @CsvSource({"0, 1, 2", "4, 1, 2", "2, 0, 2", "2, 3, 2", "2, 1, 0", "2, 1, 5"})
  void refusesARoomWhoseOuterFaceDiffers(final int x, final int y, final int z) {
    final List<Template> end = rooms("end", "vault_room_a", "b", "c");
    end.get(2).set(x, y, z, "minecraft:glass");
    assertThrows(
        IllegalStateException.class,
        () ->
            RoomSocket.check(
                Map.of(
                    "heistcraft:vault_rooms/a/end",
                    end,
                    "heistcraft:vault_rooms/a/side",
                    rooms("side", "vault_room_a", "b", "c"))));
  }

  @ParameterizedTest
  @CsvSource({
    "vault_rooms/waystation/end/vault_room_a, true",
    "vault_rooms/waystation/end/vault_room, true",
    "vault_rooms/waystation/end/vault_roomy_closet, false",
    "vault_rooms/waystation/end/store_room, false"
  })
  void knowsAVaultRoomByItsOwnName(final String path, final boolean vaultRoom) {
    assertEquals(vaultRoom, RoomSocket.isVaultRoom(path));
  }

  @ParameterizedTest
  @CsvSource({"0, 1", "1, 0", "1, 4"})
  void refusesARoomWithoutBoxSpotsOrWithTooFewOrTooManyPosts(final int boxes, final int posts) {
    final List<Template> end =
        List.of(
            room("vault_rooms/a/end/vault_room_a", 5, 4, 6),
            room("vault_rooms/a/end/b", 5, 4, 6),
            room("vault_rooms/a/end/c", 5, 4, 6, boxes, posts));
    final Map<String, List<Template>> pools =
        Map.of(
            "heistcraft:vault_rooms/a/end",
            end,
            "heistcraft:vault_rooms/a/side",
            rooms("side", "vault_room_a", "b", "c"));
    assertThrows(IllegalStateException.class, () -> RoomSocket.check(pools));
  }
}
