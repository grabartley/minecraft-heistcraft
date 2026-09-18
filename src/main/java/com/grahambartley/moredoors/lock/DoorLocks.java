package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.attachment.DoorAttachmentRegistry;
import com.grahambartley.moredoors.attachment.DoorAttachmentStore;
import com.grahambartley.moredoors.attachment.DoorAttachmentType;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

public final class DoorLocks {

  public static final DoorAttachmentType<DoorLock> TYPE =
      new DoorAttachmentType<>("door_lock", DoorLock.CODEC);

  private static final PersistentState.Type<DoorAttachmentStore<DoorLock>> PERSISTENT_TYPE =
      DoorAttachmentStore.persistentStateType(TYPE);

  private DoorLocks() {}

  public static void register() {
    DoorAttachmentRegistry.shared().register(TYPE, new LockBreakListener());
  }

  public static DoorAttachmentStore<DoorLock> store(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(PERSISTENT_TYPE, TYPE.savedDataId());
  }

  public static Optional<DoorLock> at(final ServerWorld world, final BlockPos pos) {
    return LockAnchor.of(world, pos).flatMap(anchor -> store(world).get(anchor));
  }

  public static Map<BlockPos, DoorLock> all(final ServerWorld world) {
    return store(world).snapshot();
  }

  public static void put(final ServerWorld world, final BlockPos anchor, final DoorLock lock) {
    store(world).attach(anchor, lock);
    DoorLockBroadcaster.shared().lockChanged(world, anchor, Optional.of(lock));
  }

  public static Optional<DoorLock> take(final ServerWorld world, final BlockPos anchor) {
    final Optional<DoorLock> removed = store(world).detach(anchor);
    if (removed.isPresent()) {
      DoorLockBroadcaster.shared().lockChanged(world, anchor, Optional.empty());
    }
    return removed;
  }
}
