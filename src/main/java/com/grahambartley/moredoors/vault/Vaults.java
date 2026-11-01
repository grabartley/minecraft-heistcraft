package com.grahambartley.moredoors.vault;

import com.grahambartley.moredoors.vault.alarm.VaultAlarm;
import com.grahambartley.moredoors.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.moredoors.vault.enemy.VaultEnemies;
import com.grahambartley.moredoors.vault.enemy.VaultGarrison;
import com.grahambartley.moredoors.vault.failsafe.VaultFailsafeInstall;
import com.grahambartley.moredoors.vault.heat.VaultFootsteps;
import com.grahambartley.moredoors.vault.heat.VaultTamperHeat;
import com.grahambartley.moredoors.vault.heat.VaultTicker;
import com.grahambartley.moredoors.vault.seal.SealedDoorKeeper;
import com.grahambartley.moredoors.vault.seal.VaultBlocks;
import com.grahambartley.moredoors.vault.world.VaultAdoption;
import com.grahambartley.moredoors.vault.world.VaultWorldgen;

public final class Vaults {

  private Vaults() {}

  public static void registerBlocks() {
    VaultBlocks.register();
    VaultAlarmBlocks.register();
    VaultWorldgen.register();
    VaultEnemies.register();
  }

  public static void register() {
    VaultAdoption.register();
    VaultTicker.register();
    VaultTamperHeat.register();
    VaultFootsteps.register();
    SealedDoorKeeper.register();
    VaultAlarm.register();
    VaultFailsafeInstall.register();
    VaultGarrison.register();
  }
}
