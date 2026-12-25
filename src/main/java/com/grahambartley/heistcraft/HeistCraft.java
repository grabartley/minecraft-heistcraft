package com.grahambartley.heistcraft;

import com.grahambartley.heistcraft.advancement.DoorbellGetaways;
import com.grahambartley.heistcraft.advancement.DrawbridgeCrossings;
import com.grahambartley.heistcraft.advancement.ModCriteria;
import com.grahambartley.heistcraft.alarm.AlarmListener;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.block.SaloonRests;
import com.grahambartley.heistcraft.block.entity.ModBlockEntities;
import com.grahambartley.heistcraft.camouflage.CamouflageLooks;
import com.grahambartley.heistcraft.camouflage.CamouflagePick;
import com.grahambartley.heistcraft.camouflage.CamouflageSync;
import com.grahambartley.heistcraft.command.HeistCraftCommands;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.crew.CrewRoles;
import com.grahambartley.heistcraft.crew.CrewSync;
import com.grahambartley.heistcraft.door.DoorEntityAdoption;
import com.grahambartley.heistcraft.door.DoorOperationGates;
import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.dye.DoorDyeRecipes;
import com.grahambartley.heistcraft.explosive.ExplosiveClouds;
import com.grahambartley.heistcraft.explosive.Explosives;
import com.grahambartley.heistcraft.fence.Fences;
import com.grahambartley.heistcraft.fence.HideoutFences;
import com.grahambartley.heistcraft.fence.Hideouts;
import com.grahambartley.heistcraft.fence.LockOil;
import com.grahambartley.heistcraft.gadget.Gadgets;
import com.grahambartley.heistcraft.gate.GateLeverCatchUp;
import com.grahambartley.heistcraft.gate.GateLevers;
import com.grahambartley.heistcraft.gore.Dismemberment;
import com.grahambartley.heistcraft.gunsmith.BreachingShells;
import com.grahambartley.heistcraft.gunsmith.EffectRounds;
import com.grahambartley.heistcraft.gunsmith.GunDamage;
import com.grahambartley.heistcraft.gunsmith.GunHandling;
import com.grahambartley.heistcraft.gunsmith.GunSettings;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.hatch.HatchFalls;
import com.grahambartley.heistcraft.hatch.ModHatches;
import com.grahambartley.heistcraft.hatch.RegisteredHatch;
import com.grahambartley.heistcraft.hearing.Gunfire;
import com.grahambartley.heistcraft.hearing.HeardNoises;
import com.grahambartley.heistcraft.hearing.RainCover;
import com.grahambartley.heistcraft.hearing.SubsonicHush;
import com.grahambartley.heistcraft.jam.RedstoneJams;
import com.grahambartley.heistcraft.keyhole.KeyholeCredits;
import com.grahambartley.heistcraft.keyhole.KeyholeSwitches;
import com.grahambartley.heistcraft.keyhole.KeyholeUse;
import com.grahambartley.heistcraft.knock.DoorKnocking;
import com.grahambartley.heistcraft.knock.Doorbells;
import com.grahambartley.heistcraft.lock.DoorLockSync;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockBreaking;
import com.grahambartley.heistcraft.lock.LockComponents;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockOpeningGate;
import com.grahambartley.heistcraft.lock.LockPicking;
import com.grahambartley.heistcraft.lock.LockRecipes;
import com.grahambartley.heistcraft.lock.LockUse;
import com.grahambartley.heistcraft.lock.pick.PickingSync;
import com.grahambartley.heistcraft.lock.pick.PuzzlePicking;
import com.grahambartley.heistcraft.locksmith.LocksmithShops;
import com.grahambartley.heistcraft.locksmith.LocksmithTrades;
import com.grahambartley.heistcraft.locksmith.Locksmiths;
import com.grahambartley.heistcraft.loot.ModLootConditions;
import com.grahambartley.heistcraft.loot.WorldLoot;
import com.grahambartley.heistcraft.menu.ModScreenHandlers;
import com.grahambartley.heistcraft.network.ModNetworking;
import com.grahambartley.heistcraft.plan.Blueprints;
import com.grahambartley.heistcraft.plan.board.PlanBoards;
import com.grahambartley.heistcraft.plan.board.PlanCommit;
import com.grahambartley.heistcraft.plan.follow.PlanRunTicker;
import com.grahambartley.heistcraft.registry.DoorItemGroup;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.skill.HeistSkills;
import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.heistcraft.stealth.StealthWeapons;
import com.grahambartley.heistcraft.structure.DoorOpenings;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.stun.Pins;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.Vaults;
import com.grahambartley.heistcraft.vault.bag.LootBags;
import com.grahambartley.heistcraft.vault.body.BloodTraces;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import com.grahambartley.heistcraft.vault.body.BodyCatching;
import com.grahambartley.heistcraft.vault.decor.VaultDecorBlocks;
import com.grahambartley.heistcraft.vault.heat.ShotNoise;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.loot.LedgerGun;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.pocket.Pickpocketing;
import com.grahambartley.heistcraft.vault.unique.UniqueItems;
import com.grahambartley.heistcraft.village.theft.VillageThefts;
import com.grahambartley.heistcraft.wanted.WantedLevels;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HeistCraft implements ModInitializer {
  public static final String MOD_ID = "heistcraft";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  @Override
  public void onInitialize() {
    HeistCraftConfig.SPEC.register();
    ModNetworking.registerPayloads();
    DoorStructures.register();
    DoorEntityAdoption.register();
    DoorLocks.register();
    CamouflageLooks.register();
    SaloonRests.register();
    ModDoors.register();
    Vaults.registerBlocks();
    PlanBoards.register();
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
    Gunsmithing.register();
    GunDamage.register();
    GunHandling.register();
    GunSettings.register();
    BreachingShells.register();
    Stuns.register();
    Pins.register();
    Explosives.register();
    ExplosiveClouds.register();
    StealthWeapons.register();
    Gadgets.register();
    RedstoneJams.register();
    Dismemberment.register();
    Fences.register();
    LockOil.register();
    LocksmithTrades.register();
    LocksmithShops.register();
    Hideouts.register();
    HideoutFences.register();
    AlarmListener.register();
    CrewSync.register();
    CrewRoles.register();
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
                    UniqueItems.all(),
                    VaultKit.all(),
                    HeistGear.all(),
                    List.<Item>of(LootBags.item()),
                    Gunsmithing.all(),
                    StealthWeapons.all(),
                    Explosives.all(),
                    List.<Item>of(Blueprints.blueprint(), PlanBoards.item()),
                    VaultDecorBlocks.items(),
                    Fences.items())
                .flatMap(List::stream)
                .toList());
    DoorLockSync.register();
    CamouflageSync.register();
    PickingSync.register();
    Vaults.register();
    PlanRunTicker.register();
    PlanCommit.register();
    HeistWatchers.register();
    Pickpocketing.register();
    BodyCarrying.register();
    BodyCatching.register();
    Downed.register();
    EffectRounds.register();
    StealthWeapons.registerBehaviour();
    Gadgets.registerBehaviour();
    LedgerGun.register();
    BloodTraces.register();
    ShotNoise.register();
    HeardNoises.register();
    Gunfire.register();
    SubsonicHush.register();
    RainCover.register();
    WantedLevels.register();
    VillageThefts.register();
    HeistSkills.register();
    HeistCraftCommands.register();
    LOGGER.info("HeistCraft initialized");
  }
}
