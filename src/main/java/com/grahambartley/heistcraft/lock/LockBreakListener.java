package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.attachment.DoorAttachmentListener;
import com.grahambartley.heistcraft.attachment.DoorRemovalCause;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LockBreakListener implements DoorAttachmentListener<DoorLock> {

  @Override
  public void onRemoved(
      final ServerWorld world,
      final BlockPos pos,
      final BlockState removed,
      final DoorLock lock,
      final DoorRemovalCause cause) {
    DoorLockBroadcaster.shared().lockChanged(world, pos, Optional.empty());
    if (lock.locked()) {
      LockBreakers.breakerIn(world)
          .ifPresent(player -> LockUseEvents.OPENED.invoker().onOpened(world, pos, player));
      LockBreakers.blasterIn(world)
          .ifPresent(player -> LockUseEvents.FORCED.invoker().onOpened(world, pos, player));
    }
    final boolean creative = LockBreakers.consumeCreativeAt(world, pos);
    final HeistCraftConfig config = ServerConfigHolder.current();
    if (BuiltInLocks.isBuiltIn(removed.getBlock(), config)) {
      return;
    }
    if (LockRemoval.dropsItem(cause, creative, config.locks().dropLockOnBreak(), lock.locked())) {
      Block.dropStack(world, pos, lock.asItem());
    }
  }

  @Override
  public void onVacated(final ServerWorld world, final BlockPos from) {
    DoorLockBroadcaster.shared().lockChanged(world, from, Optional.empty());
  }

  @Override
  public void onLanded(final ServerWorld world, final BlockPos to, final DoorLock lock) {
    DoorLockBroadcaster.shared().lockChanged(world, to, Optional.of(lock));
  }
}
