package com.grahambartley.moredoors.lock;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class PuzzleResolution {

  private PuzzleResolution() {}

  static PuzzleStep work(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final DoorLock lock) {
    final PuzzleAttempt worked = attempt.worked();
    if (worked.heldAngle() != attempt.heldAngle()) {
      PuzzleEvents.PICK_MOVED.invoker().onPickMoved(player, worked.puzzle(), worked.heldAngle());
    }
    if (worked.isSolved()) {
      return solved(world, player, worked, lock);
    }
    if (worked.hasSlipped()) {
      return slipped(world, player, worked);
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
        ending == PickEnding.ABANDONED
            && Lockpicks.chip(player, PickWear.LETTING_GO + attempt.leftoverWear());
    LockFeedback.give(
        world,
        attempt.anchor(),
        player,
        broke ? LockOutcome.PICK_BROKEN : LockOutcome.PICK_GIVEN_UP);
    if (ending == PickEnding.ABANDONED) {
      LockTamperEvents.TAMPERED
          .invoker()
          .onTampered(world, attempt.anchor(), broke ? LockTamper.SNAPPED : LockTamper.GAVE_UP);
    }
  }

  static void walkedOff(final ServerPlayerEntity player, final PuzzleAttempt attempt) {
    Lockpicks.chip(player, attempt.leftoverWear());
  }

  private static PuzzleStep solved(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final DoorLock lock) {
    PuzzleAttempts.shared().close(player.getUuid());
    PickTargets.sprung(world, attempt.anchor(), lock);
    LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICKED);
    if (Lockpicks.chip(player, attempt.leftoverWear())) {
      LockTamperEvents.TAMPERED.invoker().onTampered(world, attempt.anchor(), LockTamper.SNAPPED);
    }
    return new PuzzleStep(attempt, PickFinish.UNLOCKED);
  }

  private static PuzzleStep slipped(
      final ServerWorld world, final ServerPlayerEntity player, final PuzzleAttempt attempt) {
    final PuzzleAttempt released = attempt.slipped();
    if (Lockpicks.chip(player, attempt.puzzle().difficulty().wearPerSlip())) {
      PuzzleAttempts.shared().close(player.getUuid());
      LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICK_BROKEN);
      LockTamperEvents.TAMPERED.invoker().onTampered(world, attempt.anchor(), LockTamper.SNAPPED);
      return new PuzzleStep(released, PickFinish.SNAPPED);
    }
    PuzzleAttempts.shared().replace(player.getUuid(), released);
    LockTamperEvents.TAMPERED.invoker().onTampered(world, attempt.anchor(), LockTamper.SLIPPED);
    LockFeedback.scrape(world, attempt.anchor(), player);
    return new PuzzleStep(released, PickFinish.NONE);
  }
}
