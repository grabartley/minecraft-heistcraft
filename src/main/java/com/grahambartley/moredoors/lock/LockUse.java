package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.door.DoorPowerSettling;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class LockUse {

  private LockUse() {}

  public static void register() {
    UseBlockCallback.EVENT.register(LockUse::onUseBlock);
  }

  static ActionResult onUseBlock(
      final PlayerEntity player, final World world, final Hand hand, final BlockHitResult hit) {
    if (hand != Hand.MAIN_HAND || !(world instanceof ServerWorld serverWorld)) {
      return ActionResult.PASS;
    }
    final Optional<BlockPos> anchor = LockAnchor.of(serverWorld, hit.getBlockPos());
    if (anchor.isEmpty()) {
      return ActionResult.PASS;
    }
    return resolve(serverWorld, anchor.get(), player, player.getStackInHand(hand));
  }

  private static ActionResult resolve(
      final ServerWorld world,
      final BlockPos anchor,
      final PlayerEntity player,
      final ItemStack held) {
    final LockConfig locks = ServerConfigHolder.current().locks();
    final boolean enabled = locks.locksEnabled();
    final Optional<DoorLock> fitted = DoorLocks.store(world).get(anchor);
    final LockOutcome application =
        player.isSneaking() && fitted.isPresent()
            ? LockOutcome.PASS
            : LockApplication.decide(
                held, fitted, LockableDoors.isLockable(world.getBlockState(anchor)));

    if (application != LockOutcome.PASS) {
      return act(
          world,
          anchor,
          player,
          enabled
              ? LockApplication.apply(world, anchor, player, held, application)
              : LockOutcome.DISABLED);
    }
    if (!enabled || fitted.isEmpty()) {
      return ActionResult.PASS;
    }
    final LockOutcome outcome =
        LockInteraction.decide(
            fitted.get(), player.isSneaking(), KeyAccess.hasAccess(player, fitted.get().id()));
    if (outcome == LockOutcome.NO_KEY) {
      final LockOutcome picking = beginPicking(anchor, player, fitted.get(), locks);
      if (picking != LockOutcome.PASS) {
        return act(world, anchor, player, picking);
      }
    }
    if (outcome == LockOutcome.UNLOCKED || outcome == LockOutcome.LOCKED) {
      DoorLocks.put(world, anchor, fitted.get().toggled());
    }
    if (outcome == LockOutcome.UNLOCKED) {
      DoorPowerSettling.settle(world, anchor);
    }
    return act(world, anchor, player, outcome);
  }

  private static LockOutcome beginPicking(
      final BlockPos anchor,
      final PlayerEntity player,
      final DoorLock lock,
      final LockConfig locks) {
    final LockOutcome decided =
        PickDecision.decide(
            Lockpicks.isLockpick(player.getMainHandStack()), lock, locks.lockpickingEnabled());
    if (decided != LockOutcome.PICKING) {
      return decided;
    }
    if (locks.picking().minigameEnabled() && player instanceof ServerPlayerEntity server) {
      final Optional<PickTier> tier = PickTiers.of(lock.metal());
      if (tier.isPresent() && PuzzlePicking.open(server, anchor, lock, tier.get())) {
        return LockOutcome.PICKING;
      }
      return PuzzleAttempts.shared().isPickingAt(player.getUuid(), anchor)
          ? LockOutcome.BUSY
          : LockOutcome.PASS;
    }
    if (PickAttempts.shared().start(player, anchor, lock, locks.picking().durations())) {
      return LockOutcome.PICKING;
    }
    return PickAttempts.shared().isPickingAt(player.getUuid(), anchor)
        ? LockOutcome.BUSY
        : LockOutcome.PASS;
  }

  private static ActionResult act(
      final ServerWorld world,
      final BlockPos anchor,
      final PlayerEntity player,
      final LockOutcome outcome) {
    if (outcome == LockOutcome.PASS) {
      return ActionResult.PASS;
    }
    LockFeedback.give(world, anchor, player, outcome);
    return ActionResult.SUCCESS;
  }
}
