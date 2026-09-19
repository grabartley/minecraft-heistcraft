package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.door.DoorPowerSettling;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class PuzzleResolution {

  private PuzzleResolution() {}

  static void resolve(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final DoorLock lock,
      final PinOutcome outcome) {
    switch (outcome) {
      case SET -> set(world, player, attempt);
      case SOLVED -> solved(world, player, attempt, lock);
      case BINDING -> binding(world, player, attempt);
      case STALE -> PuzzleAttempts.shared().replace(player.getUuid(), attempt);
    }
  }

  static void gaveUp(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final PickEnding ending) {
    final boolean broke = ending == PickEnding.ABANDONED && snaps(world, player);
    LockFeedback.give(
        world,
        attempt.anchor(),
        player,
        broke ? LockOutcome.PICK_BROKEN : LockOutcome.PICK_GIVEN_UP);
  }

  private static void set(
      final ServerWorld world, final ServerPlayerEntity player, final PuzzleAttempt attempt) {
    final PuzzleAttempt advanced = attempt.advanced();
    PuzzleAttempts.shared().replace(player.getUuid(), advanced);
    PuzzleProgress.report(player, advanced.pinsSet(), PinOutcome.SET);
    LockFeedback.scrape(world, attempt.anchor());
  }

  private static void solved(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final DoorLock lock) {
    PuzzleAttempts.shared().close(player.getUuid());
    PuzzleProgress.report(player, attempt.puzzle().pins(), PinOutcome.SOLVED);
    player.closeHandledScreen();
    DoorLocks.put(world, attempt.anchor(), lock.toggled());
    DoorPowerSettling.settle(world, attempt.anchor());
    LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICKED);
  }

  private static void binding(
      final ServerWorld world, final ServerPlayerEntity player, final PuzzleAttempt attempt) {
    final boolean broke = snaps(world, player);
    PuzzleProgress.report(player, attempt.pinsSet(), PinOutcome.BINDING);
    if (!broke) {
      PuzzleAttempts.shared().replace(player.getUuid(), attempt);
      LockFeedback.scrape(world, attempt.anchor());
      return;
    }
    PuzzleAttempts.shared().close(player.getUuid());
    player.closeHandledScreen();
    LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICK_BROKEN);
  }

  private static boolean snaps(final ServerWorld world, final ServerPlayerEntity player) {
    return Lockpicks.snapOne(
        player,
        ServerConfigHolder.current().locks().picking().breakChance(),
        world.getRandom().nextDouble());
  }
}
