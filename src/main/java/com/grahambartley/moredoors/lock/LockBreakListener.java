package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.attachment.DoorAttachmentListener;
import com.grahambartley.moredoors.attachment.DoorRemovalCause;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LockBreakListener implements DoorAttachmentListener<DoorLock> {

  @Override
  public void onRemoved(
      final ServerWorld world,
      final BlockPos pos,
      final DoorLock lock,
      final DoorRemovalCause cause) {
    DoorLockBroadcaster.shared().lockChanged(world, pos, Optional.empty());
    if (LockRemoval.dropsItem(
        cause,
        LockBreakers.isCreativeAt(pos),
        ServerConfigHolder.current().locks().dropLockOnBreak(),
        lock.locked())) {
      Block.dropStack(world, pos, lock.asItem());
    }
  }

  @Override
  public void onMoved(
      final ServerWorld world, final BlockPos from, final BlockPos to, final DoorLock lock) {
    DoorLockBroadcaster.shared().lockChanged(world, from, Optional.empty());
    DoorLockBroadcaster.shared().lockChanged(world, to, Optional.of(lock));
  }
}
