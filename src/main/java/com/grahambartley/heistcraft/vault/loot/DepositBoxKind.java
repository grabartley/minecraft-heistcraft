package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import net.minecraft.util.StringIdentifiable;

public enum DepositBoxKind implements StringIdentifiable {
  ORDINARY("ordinary"),
  TOP("top"),
  BONUS("bonus"),
  RESCUE("rescue"),
  LOCKER("locker"),
  CREW("crew");

  private final String id;

  DepositBoxKind(final String id) {
    this.id = id;
  }

  @Override
  public String asString() {
    return id;
  }

  public boolean isShared() {
    return this == ORDINARY || this == TOP || this == BONUS || this == LOCKER;
  }

  public boolean countsTowardAllTheLoot() {
    return this == ORDINARY || this == TOP;
  }

  public VaultFixture fixture() {
    return switch (this) {
      case RESCUE -> VaultFixture.RESCUE_BOX;
      case LOCKER -> VaultFixture.LOCKER;
      case CREW -> VaultFixture.CREW_BOX;
      case ORDINARY, TOP, BONUS -> VaultFixture.DEPOSIT_BOX;
    };
  }
}
