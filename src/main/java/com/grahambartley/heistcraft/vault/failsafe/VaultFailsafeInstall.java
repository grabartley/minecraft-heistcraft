package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.util.Identifier;

public final class VaultFailsafeInstall {

  private VaultFailsafeInstall() {}

  public static void register() {
    VaultFailsafes.install(id("tidewatch"), TidewatchFailsafe::new);
    VaultFailsafes.install(id("pour"), MintFailsafe::new);
    VaultFailsafes.install(id("cistern"), BankFailsafe::new);
    VaultFailsafes.install(id("moat"), ReserveFailsafe::new);
    VaultFailsafes.install(id("chains"), TreasuryFailsafe::new);
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }
}
