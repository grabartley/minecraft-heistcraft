package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.door.DoorPowerSettling;
import com.grahambartley.heistcraft.lock.pick.PickAttempts;
import com.grahambartley.heistcraft.lock.pick.PickTiers;
import com.grahambartley.heistcraft.lock.pick.PuzzleAttempts;
import com.grahambartley.heistcraft.lock.pick.PuzzlePicking;
import com.grahambartley.heistcraft.vault.seal.SealedDoorExits;
import com.grahambartley.heistcraft.vault.seal.SealedDoors;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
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
    final HeistCraftConfig config = ServerConfigHolder.current();
    final BlockState state = world.getBlockState(anchor);
    if (SealedDoorExits.letThrough(world, anchor, state, player)) {
      return ActionResult.SUCCESS;
    }
    SealedDoorExits.freeFor(world, anchor, state, player);
    final LockConfig locks = TrapdoorLocks.rulesFor(config, state);
    final Optional<DoorLock> fitted = DoorLocks.store(world).get(anchor);
    final LockOutcome ruled =
        LockUseDecision.decide(
            held,
            fitted,
            LockFitting.of(state, config),
            KeyAccess.isKey(held),
            fitted.filter(lock -> KeyAccess.grantsAccess(held, lock.id())).isPresent(),
            locks);
    final LockOutcome decided = SealedDoors.isSealed(state) ? ruled.onSealedDoor() : ruled;
    return switch (decided) {
      case FITTED ->
          act(world, anchor, player, LockApplication.apply(world, anchor, player, held, decided));
      case PICKING -> act(world, anchor, player, beginPicking(anchor, player, fitted.get(), locks));
      case LOCKED, UNLOCKED ->
          act(world, anchor, player, toggle(world, anchor, fitted.get(), decided));
      default -> act(world, anchor, player, decided);
    };
  }

  private static LockOutcome toggle(
      final ServerWorld world,
      final BlockPos anchor,
      final DoorLock lock,
      final LockOutcome decided) {
    DoorLocks.put(world, anchor, lock.toggled());
    if (decided == LockOutcome.UNLOCKED) {
      DoorPowerSettling.settle(world, anchor);
    }
    return decided;
  }

  public static LockOutcome beginPicking(
      final BlockPos anchor,
      final PlayerEntity player,
      final DoorLock lock,
      final LockConfig locks) {
    if (locks.picking().minigameEnabled() && player instanceof ServerPlayerEntity server) {
      final Optional<PickTier> tier = PickTiers.of(lock.metal());
      if (tier.isPresent() && PuzzlePicking.open(server, anchor, lock, tier.get())) {
        return LockOutcome.PICKING;
      }
      return PuzzleAttempts.shared().isPickingAt(player.getUuid(), anchor)
          ? LockOutcome.BUSY
          : LockOutcome.NO_KEY;
    }
    if (PickAttempts.shared().start(player, anchor, lock, locks.picking().durations())) {
      return LockOutcome.PICKING;
    }
    return PickAttempts.shared().isPickingAt(player.getUuid(), anchor)
        ? LockOutcome.BUSY
        : LockOutcome.NO_KEY;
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
