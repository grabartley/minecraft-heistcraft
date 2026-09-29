package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.door.DoorPowerSettling;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class PuzzleResolution {

  private PuzzleResolution() {}

  static void steer(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleStep step,
      final DoorLock lock) {
    final PuzzleAttempt attempt = step.attempt();
    LockFeedback.pinMoved(world, attempt.anchor(), step.event());
    if (attempt.isSolved()) {
      PuzzleAttempts.shared().close(player.getUuid());
      player.closeHandledScreen();
      DoorLocks.put(world, attempt.anchor(), lock.toggled());
      DoorPowerSettling.settle(world, attempt.anchor());
      LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICKED);
      return;
    }
    PuzzleAttempts.shared().replace(player.getUuid(), attempt);
  }

  static PuzzleAttempt work(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final PickTier tier) {
    final PuzzleAttempt worked = attempt.worked();
    if (worked.hasStrained()) {
      return strained(world, player, worked, tier);
    }
    PuzzleAttempts.shared().replace(player.getUuid(), worked);
    return worked;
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

  private static PuzzleAttempt strained(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final PickTier tier) {
    final boolean snapped = Lockpicks.chip(player, PickWear.strainOn(tier));
    final PuzzleAttempt eased = attempt.eased();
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
