package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class WaystationTest {

  @TempDir Path out;

  @Test
  void buildsEveryTemplateInPoolOrder() {
    final List<String> paths = new ArrayList<>();
    for (final Template template : new Waystation().build().templates()) {
      paths.add(template.path());
    }
    assertEquals(
        List.of(
            "vault/waystation/road_a",
            "vault/waystation/road_b",
            "vault/waystation/road_end",
            "vault/waystation/cellar_a",
            "vault/waystation/cellar_b",
            "vault/waystation/vault_stair_a",
            "vault/waystation/vault_stair_b",
            "vault/waystation/vault_hall_a",
            "vault/waystation/vault_hall_b",
            "vault_rooms/waystation/end/vault_room_a",
            "vault_rooms/waystation/end/vault_room_b",
            "vault_rooms/waystation/end/store_room",
            "vault_rooms/waystation/end/guard_room",
            "vault_rooms/waystation/end/assay_office",
            "vault_rooms/waystation/side/vault_room_a",
            "vault_rooms/waystation/side/vault_room_b",
            "vault_rooms/waystation/side/store_room",
            "vault_rooms/waystation/side/guard_room",
            "vault_rooms/waystation/side/assay_office",
            "vault/waystation/plains/cabin_a",
            "vault/waystation/plains/cabin_b",
            "vault/waystation/taiga/cabin_a",
            "vault/waystation/taiga/cabin_b",
            "vault/waystation/meadow/cabin_a",
            "vault/waystation/meadow/cabin_b"),
        paths);
  }

  static Stream<Arguments> pools() {
    return Stream.of(
        Arguments.of(
            "road",
            List.of("road_a:3", "road_b:3", "road_end:2"),
            "heistcraft:vault/worn_road",
            "terrain_matching"),
        Arguments.of(
            "cellar",
            List.of("cellar_a:1", "cellar_b:1"),
            "heistcraft:vault/weathered_masonry",
            "rigid"),
        Arguments.of(
            "vault_stair",
            List.of("vault_stair_a:1", "vault_stair_b:1"),
            "heistcraft:vault/weathered_masonry",
            "rigid"),
        Arguments.of(
            "vault_hall",
            List.of("vault_hall_a:1", "vault_hall_b:1"),
            "heistcraft:vault/weathered_masonry",
            "rigid"),
        Arguments.of(
            "taiga/cabin",
            List.of("taiga/cabin_a:1", "taiga/cabin_b:1"),
            "heistcraft:vault/weathered_masonry",
            "rigid"));
  }

  @ParameterizedTest
  @MethodSource("pools")
  void writesPoolMembersWithTheirWeights(
      final String pool,
      final List<String> members,
      final String processors,
      final String projection)
      throws IOException {
    new Waystation().build().write(new OutputTree(out), new HashSet<>());
    final JsonObject json =
        JsonParser.parseString(
                Files.readString(
                    out.resolve("worldgen/template_pool/vault/waystation/" + pool + ".json")))
            .getAsJsonObject();
    final JsonArray elements = json.getAsJsonArray("elements");
    final List<String> found = new ArrayList<>();
    for (final JsonElement entry : elements) {
      final JsonObject element = entry.getAsJsonObject().getAsJsonObject("element");
      found.add(
          element.get("location").getAsString().replace("heistcraft:vault/waystation/", "")
              + ":"
              + entry.getAsJsonObject().get("weight").getAsInt());
      assertEquals(processors, element.get("processors").getAsString());
      assertEquals(projection, element.get("projection").getAsString());
    }
    assertEquals(members, found);
  }

  @ParameterizedTest
  @ValueSource(strings = {"end", "side"})
  void fillsEachRoomSocketWithBothVaultRoomsAndThreeOtherRooms(final String socket)
      throws IOException {
    new Waystation().build().write(new OutputTree(out), new HashSet<>());
    final JsonObject json =
        JsonParser.parseString(
                Files.readString(
                    out.resolve(
                        "worldgen/template_pool/vault_rooms/waystation/" + socket + ".json")))
            .getAsJsonObject();
    final List<String> found = new ArrayList<>();
    for (final JsonElement entry : json.getAsJsonArray("elements")) {
      final JsonObject element = entry.getAsJsonObject().getAsJsonObject("element");
      found.add(
          element
              .get("location")
              .getAsString()
              .replace("heistcraft:vault_rooms/waystation/" + socket + "/", ""));
      assertEquals("heistcraft:vault/weathered_masonry", element.get("processors").getAsString());
    }
    assertEquals(
        List.of("vault_room_a", "vault_room_b", "store_room", "guard_room", "assay_office"), found);
  }

  @Test
  void jacketsTheVaultRoomsInStoneBricks() {
    final Template room =
        new Waystation()
            .build().templates().stream()
                .filter(t -> t.path().equals("vault_rooms/waystation/side/vault_room_a"))
                .findFirst()
                .orElseThrow();
    assertEquals(VaultRoom.W + 2, room.sizeX());
    assertEquals("minecraft:stone_bricks", room.get(0, 0, 0));
  }
}
