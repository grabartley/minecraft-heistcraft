package com.grahambartley.moredoors.vault;

import com.grahambartley.moredoors.vault.heat.VaultTamperHeat;
import com.grahambartley.moredoors.vault.heat.VaultTicker;
import com.grahambartley.moredoors.vault.seal.VaultBlocks;
import com.grahambartley.moredoors.vault.world.VaultAdoption;
import com.grahambartley.moredoors.vault.world.VaultWorldgen;

public final class Vaults {

  private Vaults() {}

  public static void registerBlocks() {
    VaultBlocks.register();
    VaultWorldgen.register();
  }

  public static void register() {
    VaultAdoption.register();
    VaultTicker.register();
    VaultTamperHeat.register();
  }
}
