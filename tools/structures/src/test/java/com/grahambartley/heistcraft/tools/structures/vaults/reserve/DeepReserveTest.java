package com.grahambartley.heistcraft.tools.structures.vaults.reserve;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;

class DeepReserveTest {

  private final List<Template> templates = new DeepReserve().build().templates();

  @Test
  void buildsSevenPiecesInEachVariant() {
    assertEquals(14, templates.size());
    for (final String piece :
        List.of(
            "shaft_upper",
            "shaft_mid",
            "shaft_lower",
            "gallery",
            "side_room",
            "vault_room",
            "head")) {
      for (final String v : DeepReserve.VARIANTS) {
        assertTrue(
            templates.stream()
                .anyMatch(t -> t.path().equals("vault/deep_reserve/" + piece + "_" + v)),
            piece + "_" + v);
      }
    }
  }

  @Test
  void theVaultRoomIsJacketedAndWeathered() {
    final Template room = find("vault/deep_reserve/vault_room_a");
    assertEquals(List.of(27, 14, 25), List.of(room.sizeX(), room.sizeY(), room.sizeZ()));
    assertEquals(DeepReserve.WEATHERED, room.processors());
  }

  @Test
  void theLowerShaftAndGalleryCreep() {
    assertEquals(DeepReserve.CREEP, find("vault/deep_reserve/shaft_lower_b").processors());
    assertEquals(DeepReserve.CREEP, find("vault/deep_reserve/gallery_a").processors());
    assertEquals("minecraft:empty", find("vault/deep_reserve/head_a").processors());
  }

  private Template find(final String path) {
    return templates.stream().filter(t -> t.path().equals(path)).findFirst().orElseThrow();
  }
}
