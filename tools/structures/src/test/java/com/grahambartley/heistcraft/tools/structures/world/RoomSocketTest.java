package com.grahambartley.heistcraft.tools.structures.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RoomSocketTest {

  private final RoomSocket socket = new RoomSocket("waystation", "end");

  @Test
  void namesItsPoolUnderTheVaultRoomsFolder() {
    assertEquals("heistcraft:vault_rooms/waystation/end", socket.pool());
  }

  @Test
  void keepsEachVariantInsideItsPoolFolder() {
    assertEquals("vault_rooms/waystation/end/store_room", socket.path("store_room"));
  }
}
