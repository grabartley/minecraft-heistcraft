package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.util.Identifier;

public final class VaultFailsafeInstall {

  private VaultFailsafeInstall() {}

  public static void register() {
    VaultFailsafes.install(id("tidewatch"), new TidewatchFailsafe());
    VaultFailsafes.install(id("pour"), new MintFailsafe());
    VaultFailsafes.install(id("cistern"), new BankFailsafe());
    VaultFailsafes.install(id("moat"), new ReserveFailsafe());
    VaultFailsafes.install(id("chains"), new TreasuryFailsafe());
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }
}
