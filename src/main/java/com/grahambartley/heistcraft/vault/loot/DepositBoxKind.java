package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import net.minecraft.util.StringIdentifiable;

public enum DepositBoxKind implements StringIdentifiable {
  ORDINARY("ordinary"),
  TOP("top"),
  BONUS("bonus"),
  RESCUE("rescue");

  private final String id;

  DepositBoxKind(final String id) {
    this.id = id;
  }

  @Override
  public String asString() {
    return id;
  }

  public VaultFixture fixture() {
    return this == RESCUE ? VaultFixture.RESCUE_BOX : VaultFixture.DEPOSIT_BOX;
  }
}
