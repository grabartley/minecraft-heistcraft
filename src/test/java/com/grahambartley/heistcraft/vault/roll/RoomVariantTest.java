package com.grahambartley.heistcraft.vault.roll;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RoomVariantTest {

  @Test
  @DisplayName("a variant is the vault room when its template is one")
  void vaultRoom() {
    assertTrue(
        new RoomVariant("heistcraft:vault_rooms/waystation/end/vault_room_a", RoomSpots.NONE)
            .vaultRoom());
    assertFalse(
        new RoomVariant("heistcraft:vault_rooms/waystation/end/store_room", RoomSpots.NONE)
            .vaultRoom());
  }
}
