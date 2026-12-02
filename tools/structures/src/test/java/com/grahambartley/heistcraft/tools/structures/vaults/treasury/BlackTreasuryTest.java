package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import com.grahambartley.heistcraft.tools.structures.world.Pools;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BlackTreasuryTest {

  @TempDir Path out;

  private JsonObject element(final String pool, final int index) throws IOException {
    new BlackTreasury().build().write(new OutputTree(out), new LinkedHashSet<>());
    final String json =
        Files.readString(
            out.resolve("worldgen/template_pool/vault/black_treasury/" + pool + ".json"));
    return JsonParser.parseString(json)
        .getAsJsonObject()
        .getAsJsonArray("elements")
        .get(index)
        .getAsJsonObject();
  }

  @Test
  void buildsBothVariantsOfEveryPiece() {
    final List<String> paths =
        new BlackTreasury().build().templates().stream().map(Template::path).toList();
    assertEquals(16, paths.size());
    for (final String piece :
        List.of(
            "bridge",
            "landing",
            "vault_room",
            "vault_keel",
            "vault_roof",
            "skin_side",
            "skin_end",
            "gatehouse")) {
      assertTrue(paths.contains("vault/black_treasury/" + piece + "_a"));
      assertTrue(paths.contains("vault/black_treasury/" + piece + "_b"));
    }
  }

  @ParameterizedTest
  @CsvSource({
    "bridge, 1, heistcraft:vault/black_treasury/bridge_b, heistcraft:vault/scorched_blackstone",
    "gatehouse, 0, heistcraft:vault/black_treasury/gatehouse_a, heistcraft:vault/scorched_blackstone",
    "vault_room, 0, heistcraft:vault/black_treasury/vault_room_a, minecraft:empty"
  })
  void onlyTheVaultRoomEscapesTheScorch(
      final String pool, final int index, final String location, final String processors)
      throws IOException {
    final JsonObject element = element(pool, index);
    assertEquals(1, element.get("weight").getAsInt());
    final JsonObject inner = element.getAsJsonObject("element");
    assertEquals(location, inner.get("location").getAsString());
    assertEquals(processors, inner.get("processors").getAsString());
  }

  @Test
  void jacketsTheVaultRoomInTreasuryStone() {
    final Pools pools = new BlackTreasury().build();
    final Template room =
        pools.templates().stream()
            .filter(t -> t.path().equals("vault/black_treasury/vault_room_a"))
            .findFirst()
            .orElseThrow();
    assertEquals(List.of(35, 24, 35), List.of(room.sizeX(), room.sizeY(), room.sizeZ()));
    assertEquals("minecraft:cracked_polished_blackstone_bricks", room.get(0, 0, 0));
  }
}
