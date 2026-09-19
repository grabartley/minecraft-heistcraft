package com.grahambartley.moredoors;

import com.grahambartley.moredoors.block.SaloonRests;
import com.grahambartley.moredoors.command.MoreDoorsCommands;
import com.grahambartley.moredoors.door.DoorOperationGates;
import com.grahambartley.moredoors.lock.DoorLockSync;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockBreaking;
import com.grahambartley.moredoors.lock.LockComponents;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockOpeningGate;
import com.grahambartley.moredoors.lock.LockPicking;
import com.grahambartley.moredoors.lock.LockRecipes;
import com.grahambartley.moredoors.lock.LockSounds;
import com.grahambartley.moredoors.lock.LockUse;
import com.grahambartley.moredoors.network.ModNetworking;
import com.grahambartley.moredoors.network.ServerConfigSync;
import com.grahambartley.moredoors.registry.DoorItemGroup;
import com.grahambartley.moredoors.registry.ModDoors;
import com.grahambartley.moredoors.structure.DoorStructures;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MoreDoors implements ModInitializer {
  public static final String MOD_ID = "more-doors";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  @Override
  public void onInitialize() {
    DoorStructures.register();
    DoorLocks.register();
    SaloonRests.register();
    ModDoors.register();
    LockComponents.register();
    LockItems.register();
    LockRecipes.register();
    LockSounds.register();
    DoorOperationGates.shared().register(new LockOpeningGate());
    LockUse.register();
    LockBreaking.register();
    LockPicking.register();
    DoorItemGroup.register(ModDoors::doors, LockItems::all);
    ModNetworking.registerPayloads();
    ServerConfigSync.register();
    DoorLockSync.register();
    MoreDoorsCommands.register();
    LOGGER.info("More Doors initialized");
  }
}
