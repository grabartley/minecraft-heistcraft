package com.grahambartley.moredoors.client.lock;

import com.grahambartley.moredoors.attachment.AttachmentHolders;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.KeyAccess;
import com.grahambartley.moredoors.lock.LockFitting;
import com.grahambartley.moredoors.lock.LockOutcome;
import com.grahambartley.moredoors.lock.LockUseDecision;
import com.grahambartley.moredoors.lock.TrapdoorLocks;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public final class ClientLockUse implements UseBlockCallback {

  private final ClientDoorLocks locks;
  private final Supplier<MoreDoorsConfig> config;
  private final BiPredicate<PlayerEntity, UUID> keyAccess;

  public ClientLockUse(final ClientDoorLocks locks, final Supplier<MoreDoorsConfig> config) {
    this(locks, config, KeyAccess::hasAccess);
  }

  public ClientLockUse(
      final ClientDoorLocks locks,
      final Supplier<MoreDoorsConfig> config,
      final BiPredicate<PlayerEntity, UUID> keyAccess) {
    this.locks = locks;
    this.config = config;
    this.keyAccess = keyAccess;
  }

  @Override
  public ActionResult interact(
      final PlayerEntity player, final World world, final Hand hand, final BlockHitResult hit) {
    if (!world.isClient() || hand != Hand.MAIN_HAND) {
      return ActionResult.PASS;
    }
    final BlockState state = world.getBlockState(hit.getBlockPos());
    if (!AttachmentHolders.holds(state.getBlock())) {
      return ActionResult.PASS;
    }
    final Optional<DoorLock> fitted = locks.guarding(hit.getBlockPos());
    final LockOutcome expected =
        LockUseDecision.decide(
            player.getStackInHand(hand),
            fitted,
            LockFitting.of(state, config.get()),
            player.isSneaking(),
            fitted.filter(lock -> keyAccess.test(player, lock.id())).isPresent(),
            TrapdoorLocks.rulesFor(config.get(), state));
    return expected == LockOutcome.PASS ? ActionResult.PASS : ActionResult.SUCCESS;
  }
}
