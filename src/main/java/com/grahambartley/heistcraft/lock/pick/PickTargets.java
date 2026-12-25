package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.door.DoorPowerSettling;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockUseEvents;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class PickTargets {

  private PickTargets() {}

  public static Optional<DoorLock> at(final ServerWorld world, final BlockPos anchor) {
    return world.getBlockEntity(anchor) instanceof PickTarget target
        ? target.asLock()
        : DoorLocks.store(world).get(anchor);
  }

  static int picksNeeded(final World world, final BlockPos anchor) {
    return world.getBlockEntity(anchor) instanceof PickTarget target ? target.picksNeeded() : 1;
  }

  static Optional<DoorLock> stillPickable(
      final ServerWorld world, final BlockPos anchor, final UUID lockId) {
    if (world.getBlockEntity(anchor) instanceof PickTarget target) {
      return target
          .asLock()
          .filter(lock -> lock.id().equals(lockId))
          .filter(lock -> target.isPickable());
    }
    return DoorLocks.stillLocked(world, anchor, lockId);
  }

  static void sprung(
      final ServerWorld world,
      final BlockPos anchor,
      final DoorLock lock,
      final ServerPlayerEntity picker) {
    LockUseEvents.OPENED.invoker().onOpened(world, anchor, picker);
    if (world.getBlockEntity(anchor) instanceof PickTarget target) {
      target.spring(picker);
      return;
    }
    DoorLocks.put(world, anchor, lock.toggled());
    DoorPowerSettling.settle(world, anchor);
    LockUseEvents.FORCED.invoker().onOpened(world, anchor, picker);
  }
}
