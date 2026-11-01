package com.grahambartley.moredoors.vault.failsafe;

import com.grahambartley.moredoors.vault.VaultType;

public final class VaultFailsafeInstall {

  private VaultFailsafeInstall() {}

  public static void register() {
    VaultFailsafes.install(VaultType.CUSTOMS_HOUSE, new TidewatchFailsafe());
    VaultFailsafes.install(VaultType.MINT, new MintFailsafe());
    VaultFailsafes.install(VaultType.BANK, new BankFailsafe());
    VaultFailsafes.install(VaultType.DEEP_RESERVE, new ReserveFailsafe());
    VaultFailsafes.install(VaultType.BLACK_TREASURY, new TreasuryFailsafe());
  }
}
