package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.attachment.DoorAttachmentRegistry;
import com.grahambartley.heistcraft.attachment.DoorAttachmentStore;
import com.grahambartley.heistcraft.attachment.DoorAttachmentType;
import com.grahambartley.heistcraft.attachment.DoorAttachments;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorLocks {

  public static final DoorAttachmentType<DoorLock> TYPE =
      new DoorAttachmentType<>("door_lock", DoorLock.CODEC);

  private DoorLocks() {}

  public static void register() {
    DoorAttachmentRegistry.shared().register(TYPE, new LockBreakListener());
  }

  public static DoorAttachmentStore<DoorLock> store(final ServerWorld world) {
    return DoorAttachments.of(world, TYPE);
  }

  public static Optional<DoorLock> at(final ServerWorld world, final BlockPos pos) {
    return LockAnchor.of(world, pos).flatMap(anchor -> store(world).get(anchor));
  }

  public static Map<BlockPos, DoorLock> all(final ServerWorld world) {
    return store(world).snapshot();
  }

  public static Optional<DoorLock> stillLocked(
      final ServerWorld world, final BlockPos anchor, final UUID lockId) {
    return store(world).get(anchor).filter(lock -> lock.id().equals(lockId) && lock.locked());
  }

  public static void put(final ServerWorld world, final BlockPos anchor, final DoorLock lock) {
    store(world).attach(anchor, lock);
    DoorLockBroadcaster.shared().lockChanged(world, anchor, Optional.of(lock));
  }
}
