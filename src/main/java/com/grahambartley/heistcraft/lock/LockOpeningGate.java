package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.door.DoorOperationGate;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LockOpeningGate implements DoorOperationGate {

  @Override
  public boolean allowsOpening(final ServerWorld world, final BlockPos pos) {
    if (DoorLocks.store(world).size() == 0
        || !TrapdoorLocks.enforced(ServerConfigHolder.current(), world.getBlockState(pos))) {
      return true;
    }
    return DoorLocks.at(world, pos).map(lock -> !lock.locked()).orElse(true);
  }
}
