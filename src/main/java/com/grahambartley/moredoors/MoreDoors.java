package com.grahambartley.moredoors;

import com.grahambartley.moredoors.advancement.DoorbellGetaways;
import com.grahambartley.moredoors.advancement.DrawbridgeCrossings;
import com.grahambartley.moredoors.advancement.ModCriteria;
import com.grahambartley.moredoors.alarm.AlarmListener;
import com.grahambartley.moredoors.block.SaloonRests;
import com.grahambartley.moredoors.block.entity.ModBlockEntities;
import com.grahambartley.moredoors.camouflage.CamouflageLooks;
import com.grahambartley.moredoors.camouflage.CamouflagePick;
import com.grahambartley.moredoors.camouflage.CamouflageSync;
import com.grahambartley.moredoors.command.ConfigEditRequests;
import com.grahambartley.moredoors.command.MoreDoorsCommands;
import com.grahambartley.moredoors.door.DoorOperationGates;
import com.grahambartley.moredoors.dye.DoorDyeRecipes;
import com.grahambartley.moredoors.fence.Fences;
import com.grahambartley.moredoors.fence.HideoutFences;
import com.grahambartley.moredoors.fence.Hideouts;
import com.grahambartley.moredoors.gate.GateLeverCatchUp;
import com.grahambartley.moredoors.gate.GateLevers;
import com.grahambartley.moredoors.hatch.HatchFalls;
import com.grahambartley.moredoors.hatch.ModHatches;
import com.grahambartley.moredoors.hatch.RegisteredHatch;
import com.grahambartley.moredoors.keyhole.KeyholeCredits;
import com.grahambartley.moredoors.keyhole.KeyholeSwitches;
import com.grahambartley.moredoors.keyhole.KeyholeUse;
import com.grahambartley.moredoors.knock.DoorKnocking;
import com.grahambartley.moredoors.knock.Doorbells;
import com.grahambartley.moredoors.lock.DoorLockSync;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockBreaking;
import com.grahambartley.moredoors.lock.LockComponents;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockOpeningGate;
import com.grahambartley.moredoors.lock.LockPicking;
import com.grahambartley.moredoors.lock.LockRecipes;
import com.grahambartley.moredoors.lock.LockUse;
import com.grahambartley.moredoors.lock.pick.PickingSync;
import com.grahambartley.moredoors.lock.pick.PuzzlePicking;
import com.grahambartley.moredoors.locksmith.LocksmithShops;
import com.grahambartley.moredoors.locksmith.LocksmithTrades;
import com.grahambartley.moredoors.locksmith.Locksmiths;
import com.grahambartley.moredoors.loot.ModLootConditions;
import com.grahambartley.moredoors.loot.WorldLoot;
import com.grahambartley.moredoors.menu.ModScreenHandlers;
import com.grahambartley.moredoors.network.ModNetworking;
import com.grahambartley.moredoors.network.ServerConfigSync;
import com.grahambartley.moredoors.registry.DoorItemGroup;
import com.grahambartley.moredoors.registry.ModDoors;
import com.grahambartley.moredoors.sound.ModSounds;
import com.grahambartley.moredoors.structure.AnimatedLeafAdoption;
import com.grahambartley.moredoors.structure.DoorOpenings;
import com.grahambartley.moredoors.structure.DoorStructures;
import com.grahambartley.moredoors.vault.Vaults;
import com.grahambartley.moredoors.vault.decor.VaultDecorBlocks;
import com.grahambartley.moredoors.vault.kit.VaultKit;
import com.grahambartley.moredoors.vault.loot.VaultItems;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MoreDoors implements ModInitializer {
  public static final String MOD_ID = "more-doors";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  @Override
  public void onInitialize() {
    ModNetworking.registerPayloads();
    DoorStructures.register();
    AnimatedLeafAdoption.register();
    DoorLocks.register();
    CamouflageLooks.register();
    SaloonRests.register();
    ModDoors.register();
    Vaults.registerBlocks();
    ModBlockEntities.register(ModDoors.doors());
    ModHatches.register();
    ModBlockEntities.registerHatches(ModHatches.hatches());
    LockComponents.register();
    LockItems.register();
    LockRecipes.register();
    DoorDyeRecipes.register();
    ModSounds.register();
    DoorOperationGates.shared().register(new LockOpeningGate());
    DoorOpenings.shared()
        .register(
            (world, structure, opener) ->
                ModCriteria.DOOR_OPENED.trigger(opener, structure.motion()));
    DoorOpenings.shared()
        .register(
            (world, structure, opener) -> {
              if (opener == null) {
                KeyholeCredits.shared().doorOpened(world, structure.origin());
              }
            });
    CamouflagePick.register();
    LockUse.register();
    LockBreaking.register();
    LockPicking.register();
    PuzzlePicking.register();
    Doorbells.register();
    GateLevers.register();
    GateLeverCatchUp.register();
    KeyholeSwitches.register();
    KeyholeUse.register();
    Locksmiths.register();
    Fences.register();
    LocksmithTrades.register();
    LocksmithShops.register();
    Hideouts.register();
    HideoutFences.register();
    AlarmListener.register();
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> KeyholeCredits.shared().clear());
    DoorKnocking.register();
    ModCriteria.register();
    DoorbellGetaways.register();
    DrawbridgeCrossings.register();
    HatchFalls.register();
    ModLootConditions.register();
    WorldLoot.register();
    ModScreenHandlers.register();
    DoorItemGroup.register(
        ModDoors::doors,
        () ->
            Stream.of(
                    ModHatches.hatches().stream().<Item>map(RegisteredHatch::item).toList(),
                    LockItems.all(),
                    List.<Item>of(Doorbells.item(), GateLevers.item(), Locksmiths.benchItem()),
                    KeyholeSwitches.items(),
                    VaultItems.all(),
                    VaultKit.all(),
                    VaultDecorBlocks.items(),
                    Fences.items())
                .flatMap(List::stream)
                .toList());
    ServerConfigSync.register();
    DoorLockSync.register();
    CamouflageSync.register();
    PickingSync.register();
    Vaults.register();
    MoreDoorsCommands.register();
    ConfigEditRequests.register();
    LOGGER.info("More Doors initialized");
  }
}
