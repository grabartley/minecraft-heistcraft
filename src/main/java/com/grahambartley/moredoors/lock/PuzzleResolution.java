package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.door.DoorPowerSettling;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class PuzzleResolution {

  private PuzzleResolution() {}

  static PuzzleStep work(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final DoorLock lock,
      final PickTier tier) {
    final PuzzleAttempt worked = attempt.worked();
    if (worked.isSolved()) {
      return solved(world, player, worked, lock);
    }
    if (worked.hasSlipped()) {
      return slipped(world, player, worked, tier);
    }
    if (worked.isStuck() && !attempt.isStuck()) {
      LockFeedback.stuck(world, attempt.anchor());
    }
    PuzzleAttempts.shared().replace(player.getUuid(), worked);
    return new PuzzleStep(worked, PickFinish.NONE);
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

  private static PuzzleStep solved(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final DoorLock lock) {
    PuzzleAttempts.shared().close(player.getUuid());
    DoorLocks.put(world, attempt.anchor(), lock.toggled());
    DoorPowerSettling.settle(world, attempt.anchor());
    LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICKED);
    return new PuzzleStep(attempt, PickFinish.UNLOCKED);
  }

  private static PuzzleStep slipped(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final PickTier tier) {
    final PuzzleAttempt released = attempt.slipped();
    if (Lockpicks.chip(player, PickWear.strainOn(tier))) {
      PuzzleAttempts.shared().close(player.getUuid());
      LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICK_BROKEN);
      return new PuzzleStep(released, PickFinish.SNAPPED);
    }
    PuzzleAttempts.shared().replace(player.getUuid(), released);
    LockFeedback.scrape(world, attempt.anchor());
    return new PuzzleStep(released, PickFinish.NONE);
  }
}
