package com.grahambartley.moredoors.vault;

import com.grahambartley.moredoors.vault.alarm.VaultAlarm;
import com.grahambartley.moredoors.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.moredoors.vault.decor.VaultDecorBlocks;
import com.grahambartley.moredoors.vault.deed.VaultRetirement;
import com.grahambartley.moredoors.vault.enemy.StolenGoods;
import com.grahambartley.moredoors.vault.enemy.VaultDrowned;
import com.grahambartley.moredoors.vault.enemy.VaultEnemies;
import com.grahambartley.moredoors.vault.enemy.VaultGarrison;
import com.grahambartley.moredoors.vault.enemy.VaultPostings;
import com.grahambartley.moredoors.vault.failsafe.ItemRescues;
import com.grahambartley.moredoors.vault.failsafe.VaultFailsafeInstall;
import com.grahambartley.moredoors.vault.failsafe.VaultRestoration;
import com.grahambartley.moredoors.vault.heat.VaultFightHeat;
import com.grahambartley.moredoors.vault.heat.VaultFootsteps;
import com.grahambartley.moredoors.vault.heat.VaultTamperHeat;
import com.grahambartley.moredoors.vault.heat.VaultTicker;
import com.grahambartley.moredoors.vault.kit.VaultKit;
import com.grahambartley.moredoors.vault.loot.DepositBoxes;
import com.grahambartley.moredoors.vault.loot.GetawayReward;
import com.grahambartley.moredoors.vault.loot.RescueBoxes;
import com.grahambartley.moredoors.vault.loot.VaultItems;
import com.grahambartley.moredoors.vault.loot.VaultLootTypes;
import com.grahambartley.moredoors.vault.relic.SealedDoorTools;
import com.grahambartley.moredoors.vault.seal.SealedDoorKeeper;
import com.grahambartley.moredoors.vault.seal.VaultBlocks;
import com.grahambartley.moredoors.vault.world.VaultAdoption;
import com.grahambartley.moredoors.vault.world.VaultWorldgen;

public final class Vaults {

  private Vaults() {}

  public static void registerBlocks() {
    VaultBlocks.register();
    VaultAlarmBlocks.register();
    VaultDecorBlocks.register();
    VaultWorldgen.register();
    VaultEnemies.register();
    DepositBoxes.register();
    VaultItems.register();
    VaultLootTypes.register();
    VaultKit.register();
  }

  public static void register() {
    VaultAdoption.register();
    VaultTicker.register();
    VaultTamperHeat.register();
    VaultFightHeat.register();
    VaultFootsteps.register();
    SealedDoorKeeper.register();
    VaultAlarm.register();
    VaultFailsafeInstall.register();
    VaultRestoration.register();
    VaultPostings.register();
    VaultDrowned.register();
    VaultGarrison.register();
    SealedDoorTools.register();
    VaultRetirement.register();
    GetawayReward.register();
    StolenGoods.install(VaultItems::stolenCount);
    ItemRescues.install(RescueBoxes::deposit);
    VaultKit.registerBehaviour();
  }
}
