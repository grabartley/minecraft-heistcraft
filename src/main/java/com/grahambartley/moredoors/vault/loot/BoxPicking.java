package com.grahambartley.moredoors.vault.loot;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.LockFeedback;
import com.grahambartley.moredoors.lock.LockOutcome;
import com.grahambartley.moredoors.lock.LockUse;
import com.grahambartley.moredoors.lock.pick.Lockpicks;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class BoxPicking {

  private BoxPicking() {}

  public static boolean claims(
      final ServerWorld world,
      final BlockPos pos,
      final BlockState state,
      final ServerPlayerEntity player) {
    final LockConfig locks = ServerConfigHolder.current().locks();
    if (!(world.getBlockEntity(pos) instanceof DepositBoxBlockEntity box)) {
      return false;
    }
    final Optional<DoorLock> lock = box.asLock();
    if (lock.isEmpty() || !box.isPickable()) {
      return false;
    }
    final LockOutcome outcome =
        Lockpicks.isLockpick(player.getMainHandStack())
            ? LockUse.beginPicking(pos, player, lock.get(), locks)
            : LockOutcome.BOX_LOCKED;
    LockFeedback.give(world, pos, player, outcome);
    return true;
  }
}
