package com.grahambartley.heistcraft.tools.structures.world;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
        .map(name -> new Template("vault_rooms/a/" + socket + "/" + name, 5, 4, 6))
        .toList();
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
                        new Template("vault_rooms/a/end/vault_room_a", 5, 4, 6),
                        new Template("vault_rooms/a/end/b", 5, 4, 6),
                        new Template("vault_rooms/a/end/c", 5, 4, 7)),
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
}
