package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.door.DoorOperationGate;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LockOpeningGate implements DoorOperationGate {

  @Override
  public boolean allowsOpening(final ServerWorld world, final BlockPos pos) {
    if (!ServerConfigHolder.current().locks().locksEnabled()) {
      return true;
    }
    return DoorLocks.at(world, pos).map(lock -> !lock.locked()).orElse(true);
  }
}
