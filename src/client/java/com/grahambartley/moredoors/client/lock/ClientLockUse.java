package com.grahambartley.moredoors.client.lock;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.KeyAccess;
import com.grahambartley.moredoors.lock.LockOutcome;
import com.grahambartley.moredoors.lock.LockUseDecision;
import com.grahambartley.moredoors.lock.LockableDoors;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public final class ClientLockUse implements UseBlockCallback {

  private final ClientDoorLocks locks;
  private final Supplier<LockConfig> config;

  public ClientLockUse(final ClientDoorLocks locks, final Supplier<LockConfig> config) {
    this.locks = locks;
    this.config = config;
  }

  @Override
  public ActionResult interact(
      final PlayerEntity player, final World world, final Hand hand, final BlockHitResult hit) {
    if (!world.isClient() || hand != Hand.MAIN_HAND) {
      return ActionResult.PASS;
    }
    final BlockState state = world.getBlockState(hit.getBlockPos());
    if (!(state.getBlock() instanceof DoorBlock)) {
      return ActionResult.PASS;
    }
    final Optional<DoorLock> fitted = locks.guarding(hit.getBlockPos());
    final LockOutcome expected =
        LockUseDecision.decide(
            player.getStackInHand(hand),
            fitted,
            LockableDoors.isLockable(state),
            player.isSneaking(),
            fitted.filter(lock -> KeyAccess.hasAccess(player, lock.id())).isPresent(),
            config.get());
    return expected == LockOutcome.PASS ? ActionResult.PASS : ActionResult.SUCCESS;
  }
}
