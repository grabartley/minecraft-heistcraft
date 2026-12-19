package com.grahambartley.heistcraft.vault.roll;

public record RoomVariant(String template, RoomSpots spots) {

  public static final String VAULT_ROOM = "/vault_room";

  public boolean vaultRoom() {
    return template.contains(VAULT_ROOM);
  }
}
