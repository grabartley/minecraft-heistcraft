package com.grahambartley.heistcraft.vault.roll;

public record RoomVariant(String template, RoomSpots spots) {

  public boolean vaultRoom() {
    return InteriorPlans.isVaultRoom(template);
  }
}
