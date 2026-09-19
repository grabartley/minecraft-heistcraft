package com.grahambartley.moredoors.lock;

import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LockApplication {

  private LockApplication() {}

  public static LockOutcome decide(
      final ItemStack held, final Optional<DoorLock> fitted, final boolean lockable) {
    if (held == null || held.isEmpty() || !(held.getItem() instanceof LockItem)) {
      return LockOutcome.PASS;
    }
    if (!lockable) {
      return LockOutcome.NOT_LOCKABLE;
    }
    return fitted.isPresent() ? LockOutcome.ALREADY_FITTED : LockOutcome.FITTED;
  }

  public static LockOutcome apply(
      final ServerWorld world,
      final BlockPos anchor,
      final PlayerEntity player,
      final ItemStack held,
      final LockOutcome decided) {
    if (decided != LockOutcome.FITTED) {
      return decided;
    }
    DoorLocks.put(world, anchor, DoorLock.unlockedFrom(held));
    if (player == null || !player.isCreative()) {
      held.decrement(1);
    }
    return decided;
  }
}
