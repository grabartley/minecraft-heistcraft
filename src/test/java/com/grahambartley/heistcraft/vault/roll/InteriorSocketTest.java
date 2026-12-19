package com.grahambartley.heistcraft.vault.roll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class InteriorSocketTest {

  private static final RoomVariant VAULT = new RoomVariant("p/vault_room_a", RoomSpots.NONE);
  private static final RoomVariant STORE = new RoomVariant("p/store_room", RoomSpots.NONE);

  @Test
  @DisplayName("a socket can hold the vault room when one of its variants is it")
  void holdsVaultRoom() {
    assertTrue(new InteriorSocket("p", "g", List.of(STORE, VAULT)).holdsVaultRoom());
    assertFalse(new InteriorSocket("p", "g", List.of(STORE)).holdsVaultRoom());
  }

  @Test
  @DisplayName("variants split into vault rooms and other rooms by index")
  void variantsWhere() {
    final InteriorSocket socket = new InteriorSocket("p", "g", List.of(STORE, VAULT, STORE));

    assertEquals(List.of(1), socket.variantsWhere(true));
    assertEquals(List.of(0, 2), socket.variantsWhere(false));
  }
}
