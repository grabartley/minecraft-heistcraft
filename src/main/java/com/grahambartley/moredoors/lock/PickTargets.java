package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.door.DoorPowerSettling;
import com.grahambartley.moredoors.keyhole.KeyholeSignal;
import com.grahambartley.moredoors.keyhole.KeyholeSwitchBlockEntity;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class PickTargets {

  private PickTargets() {}

  public static Optional<DoorLock> at(final ServerWorld world, final BlockPos anchor) {
    return world.getBlockEntity(anchor) instanceof KeyholeSwitchBlockEntity keyhole
        ? keyhole.asLock()
        : DoorLocks.store(world).get(anchor);
  }

  static Optional<DoorLock> stillPickable(
      final ServerWorld world, final BlockPos anchor, final UUID lockId) {
    if (world.getBlockEntity(anchor) instanceof KeyholeSwitchBlockEntity keyhole) {
      return keyhole
          .asLock()
          .filter(lock -> lock.id().equals(lockId))
          .filter(lock -> ServerConfigHolder.current().switches().keyholePickingEnabled());
    }
    return DoorLocks.stillLocked(world, anchor, lockId);
  }

  static void sprung(final ServerWorld world, final BlockPos anchor, final DoorLock lock) {
    if (world.getBlockEntity(anchor) instanceof KeyholeSwitchBlockEntity) {
      KeyholeSignal.pulse(world, anchor);
      return;
    }
    DoorLocks.put(world, anchor, lock.toggled());
    DoorPowerSettling.settle(world, anchor);
  }
}
