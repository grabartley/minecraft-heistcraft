package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockFeedback;
import com.grahambartley.heistcraft.lock.LockOutcome;
import com.grahambartley.heistcraft.lock.LockUse;
import com.grahambartley.heistcraft.lock.pick.Lockpicks;
import java.util.Optional;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class BoxPicking {

  private BoxPicking() {}

  public static boolean locksApply() {
    final LockConfig locks = ServerConfigHolder.current().locks();
    return locks.locksEnabled() && locks.lockpickingEnabled();
  }

  public static boolean claims(
      final ServerWorld world, final BlockPos pos, final ServerPlayerEntity player) {
    if (!(world.getBlockEntity(pos) instanceof DepositBoxBlockEntity box)) {
      return false;
    }
    if (locksApply() && box.getCachedState().get(DepositBoxBlock.LOCK) == BoxLock.TWIN) {
      LockFeedback.give(world, pos, player, LockOutcome.TWIN_LOCKED);
      return true;
    }
    final Optional<DoorLock> lock = box.asLock();
    if (lock.isEmpty() || !box.isPickable()) {
      return false;
    }
    final LockOutcome outcome =
        Lockpicks.isLockpick(player.getMainHandStack())
            ? onABox(
                LockUse.beginPicking(pos, player, lock.get(), ServerConfigHolder.current().locks()))
            : LockOutcome.BOX_LOCKED;
    LockFeedback.give(world, pos, player, outcome);
    return true;
  }

  static LockOutcome onABox(final LockOutcome outcome) {
    return outcome == LockOutcome.NO_KEY ? LockOutcome.BOX_LOCKED : outcome;
  }
}
