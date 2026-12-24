package com.grahambartley.heistcraft.vault;

import com.grahambartley.heistcraft.plan.Blueprints;
import com.grahambartley.heistcraft.vault.alarm.VaultAlarm;
import com.grahambartley.heistcraft.vault.alarm.VaultAlarmBlocks;
import com.grahambartley.heistcraft.vault.bag.LootBags;
import com.grahambartley.heistcraft.vault.clock.HeistClocks;
import com.grahambartley.heistcraft.vault.decor.VaultDecorBlocks;
import com.grahambartley.heistcraft.vault.deed.VaultRetirement;
import com.grahambartley.heistcraft.vault.disguise.ConcealedGuns;
import com.grahambartley.heistcraft.vault.disguise.CoverBlowing;
import com.grahambartley.heistcraft.vault.enemy.StolenGoods;
import com.grahambartley.heistcraft.vault.enemy.VaultDrowned;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.enemy.VaultGarrison;
import com.grahambartley.heistcraft.vault.enemy.VaultPostings;
import com.grahambartley.heistcraft.vault.failsafe.FailsafeClock;
import com.grahambartley.heistcraft.vault.failsafe.ItemRescues;
import com.grahambartley.heistcraft.vault.failsafe.VaultFailsafeInstall;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.heat.VaultFootsteps;
import com.grahambartley.heistcraft.vault.heat.VaultTamperHeat;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.loot.DepositBoxes;
import com.grahambartley.heistcraft.vault.loot.GetawayReward;
import com.grahambartley.heistcraft.vault.loot.RescueBoxes;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.loot.VaultLootTypes;
import com.grahambartley.heistcraft.vault.relic.SealedDoorTools;
import com.grahambartley.heistcraft.vault.result.HeistRecorder;
import com.grahambartley.heistcraft.vault.result.HeistResultSync;
import com.grahambartley.heistcraft.vault.seal.SealedDoorExits;
import com.grahambartley.heistcraft.vault.seal.SealedDoorKeeper;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import com.grahambartley.heistcraft.vault.twin.TwinKeyholes;
import com.grahambartley.heistcraft.vault.unique.UniqueItems;
import com.grahambartley.heistcraft.vault.unique.UniqueLuck;
import com.grahambartley.heistcraft.vault.world.PendingRoomRescues;
import com.grahambartley.heistcraft.vault.world.VaultAdoption;
import com.grahambartley.heistcraft.vault.world.VaultWorldgen;

public final class Vaults {

  private Vaults() {}

  public static void registerBlocks() {
    VaultBlocks.register();
    VaultAlarmBlocks.register();
    VaultDecorBlocks.register();
    VaultTypes.register();
    VaultWorldgen.register();
    VaultEnemies.register();
    DepositBoxes.register();
    TwinKeyholes.register();
    VaultItems.register();
    VaultLootTypes.register();
    VaultKit.register();
    HeistGear.register();
    UniqueItems.register();
    LootBags.register();
    Blueprints.register();
  }

  public static void register() {
    VaultAdoption.register();
    VaultTicker.register();
    VaultOccupants.register();
    HeistClocks.register();
    FailsafeClock.register();
    VaultTamperHeat.register();
    VaultFootsteps.register();
    SealedDoorKeeper.register();
    SealedDoorExits.register();
    VaultAlarm.register();
    VaultFailsafeInstall.register();
    VaultRestoration.register();
    PendingRoomRescues.register();
    VaultPostings.register();
    VaultDrowned.register();
    VaultGarrison.register();
    CoverBlowing.register();
    ConcealedGuns.register();
    SealedDoorTools.register();
    VaultRetirement.register();
    GetawayReward.register();
    HeistRecorder.register();
    UniqueLuck.register();
    HeistResultSync.register();
    StolenGoods.install(VaultItems::stolenCount);
    ItemRescues.install(RescueBoxes::deposit);
    VaultKit.registerBehaviour();
    HeistGear.registerBehaviour();
    LootBags.registerBehaviour();
    Blueprints.registerBehaviour();
  }
}
