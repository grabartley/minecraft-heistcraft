package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class RoomNamesTest {

  @ParameterizedTest
  @CsvSource({
    "vault/bank/hall_a, bank.hall",
    "vault/bank/hall, bank.hall",
    "vault/bank/level_iron, bank.level_iron",
    "vault/mint/adit_far_far_b, mint.adit_far_far",
    "vault/deep_reserve/shafts/shaft_mid_a, deep_reserve.shaft_mid",
    "vault_rooms/waystation/end/vault_room_a, waystation.vault_room",
    "vault_rooms/waystation/side/strongroom_west, waystation.strongroom_west"
  })
  @DisplayName("a room is named by its vault and piece, without the variant letter")
  void namesRooms(final String path, final String room) {
    assertEquals(Optional.of(room), RoomNames.of(path));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "vault/bank/skin_side_a",
        "vault/bank/skin_end",
        "vault/mint/vault_roof_a",
        "vault/mint/vault_keel",
        "door_pad",
        "vault/hall_a",
        "vault_rooms/waystation/end",
        "vault_rooms/waystation"
      })
  @DisplayName("shell pieces and paths outside a vault are not rooms")
  void skipsNonRooms(final String path) {
    assertEquals(Optional.empty(), RoomNames.of(path));
  }

  @Test
  @DisplayName("a room's name is translated under heistcraft.room")
  void translationKey() {
    assertEquals("heistcraft.room.bank.hall", RoomNames.translationKey("bank.hall"));
  }

  @Test
  @DisplayName("every vault room template has a name in the shipped English text")
  void everyRoomIsNamed() throws IOException {
    final Path structures = Path.of("src/main/resources/data/heistcraft/structure");
    final List<String> rooms;
    try (Stream<Path> files = Files.walk(structures)) {
      rooms =
          files
              .map(file -> structures.relativize(file).toString().replace('\\', '/'))
              .filter(path -> path.endsWith(".nbt"))
              .map(path -> path.substring(0, path.length() - ".nbt".length()))
              .flatMap(path -> RoomNames.of(path).stream())
              .distinct()
              .toList();
    }
    assertFalse(rooms.isEmpty());
    for (final String room : rooms) {
      assertTrue(
          EnglishText.shipped().has(RoomNames.translationKey(room)), "No English name for " + room);
    }
  }
}
