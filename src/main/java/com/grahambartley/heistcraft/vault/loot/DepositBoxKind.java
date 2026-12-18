package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import net.minecraft.util.StringIdentifiable;

public enum DepositBoxKind implements StringIdentifiable {
  ORDINARY("ordinary"),
  TOP("top"),
  BONUS("bonus"),
  RESCUE("rescue"),
  LOCKER("locker");

  private final String id;

  DepositBoxKind(final String id) {
    this.id = id;
  }

  @Override
  public String asString() {
    return id;
  }

  public VaultFixture fixture() {
    return switch (this) {
      case RESCUE -> VaultFixture.RESCUE_BOX;
      case LOCKER -> VaultFixture.LOCKER;
      case ORDINARY, TOP, BONUS -> VaultFixture.DEPOSIT_BOX;
    };
  }
}
