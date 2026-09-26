package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.door.DoorPowerSettling;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class PuzzleResolution {

  private PuzzleResolution() {}

  static PuzzleAttempt work(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final DoorLock lock,
      final PickTier tier) {
    final PickTension worked = attempt.tension().worked(attempt.feel());
    final PuzzleAttempt working = attempt.with(worked);
    if (worked.hasSet()) {
      return set(world, player, working, lock);
    }
    if (worked.hasStrained()) {
      return strained(world, player, working, tier);
    }
    PuzzleAttempts.shared().replace(player.getUuid(), working);
    return working;
  }

  static void gaveUp(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final PickEnding ending) {
    final boolean broke =
        ending == PickEnding.ABANDONED && Lockpicks.chip(player, PickWear.LETTING_GO);
    LockFeedback.give(
        world,
        attempt.anchor(),
        player,
        broke ? LockOutcome.PICK_BROKEN : LockOutcome.PICK_GIVEN_UP);
  }

  private static PuzzleAttempt set(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final DoorLock lock) {
    final PuzzleAttempt advanced = attempt.advanced();
    LockFeedback.scrape(world, attempt.anchor());
    if (!advanced.isSolved()) {
      PuzzleAttempts.shared().replace(player.getUuid(), advanced);
      return advanced;
    }
    PuzzleAttempts.shared().close(player.getUuid());
    player.closeHandledScreen();
    DoorLocks.put(world, attempt.anchor(), lock.toggled());
    DoorPowerSettling.settle(world, attempt.anchor());
    LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICKED);
    return advanced;
  }

  private static PuzzleAttempt strained(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final PickTier tier) {
    final boolean snapped = Lockpicks.chip(player, PickWear.strainOn(tier));
    final PuzzleAttempt eased = attempt.with(attempt.tension().eased());
    if (!snapped) {
      PuzzleAttempts.shared().replace(player.getUuid(), eased);
      LockFeedback.scrape(world, attempt.anchor());
      return eased;
    }
    PuzzleAttempts.shared().close(player.getUuid());
    player.closeHandledScreen();
    LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICK_BROKEN);
    return eased;
  }
}
