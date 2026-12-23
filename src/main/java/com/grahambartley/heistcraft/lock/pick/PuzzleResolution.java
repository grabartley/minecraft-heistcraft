package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockFeedback;
import com.grahambartley.heistcraft.lock.LockOutcome;
import com.grahambartley.heistcraft.lock.LockTamper;
import com.grahambartley.heistcraft.lock.LockTamperEvents;
import java.util.Optional;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class PuzzleResolution {

  private PuzzleResolution() {}

  static PuzzleStep work(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final DoorLock lock) {
    if (attempt.isPaused()) {
      final PuzzleAttempt ticked = attempt.pauseTicked();
      PuzzleAttempts.shared().replace(player.getUuid(), ticked);
      return new PuzzleStep(ticked, ticked.pause().reason());
    }
    final PuzzleAttempt worked = attempt.worked();
    if (worked.heldAngle() != attempt.heldAngle()) {
      PuzzleEvents.PICK_MOVED.invoker().onPickMoved(player, worked.puzzle(), worked.heldAngle());
    }
    if (worked.isSolved()) {
      return solved(world, player, worked, lock);
    }
    if (worked.hasSnapped()) {
      return snapped(world, player, worked, lock);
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
    final boolean letGo = ending == PickEnding.ABANDONED && !attempt.isReloading();
    final boolean broke =
        letGo && Lockpicks.chip(player, PickWear.LETTING_GO + attempt.leftoverWear());
    LockFeedback.give(
        world,
        attempt.anchor(),
        player,
        broke ? LockOutcome.PICK_BROKEN : LockOutcome.PICK_GIVEN_UP);
    if (letGo) {
      LockTamperEvents.TAMPERED
          .invoker()
          .onTampered(
              world, attempt.anchor(), broke ? LockTamper.SNAPPED : LockTamper.GAVE_UP, player);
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
    if (attempt.hasPicksLeft()) {
      final PuzzleAttempt next =
          attempt.pickedOnce(
              PickPuzzles.generate(attempt.puzzle().difficulty(), player.getRandom()));
      LockFeedback.halfPicked(world, attempt.anchor());
      PuzzleAttempts.shared().replace(player.getUuid(), next);
      return new PuzzleStep(next, next.pause().reason());
    }
    PuzzleAttempts.shared().close(player.getUuid());
    LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICKED);
    PickTargets.sprung(world, attempt.anchor(), lock, player);
    if (Lockpicks.chip(player, attempt.leftoverWear())) {
      LockTamperEvents.TAMPERED
          .invoker()
          .onTampered(world, attempt.anchor(), LockTamper.SNAPPED, player);
    }
    return new PuzzleStep(attempt, PickFinish.UNLOCKED);
  }

  private static PuzzleStep snapped(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final DoorLock lock) {
    if (player.isInCreativeMode()) {
      final PuzzleAttempt eased = attempt.eased(attempt.strain());
      PuzzleAttempts.shared().replace(player.getUuid(), eased);
      return new PuzzleStep(eased, PickFinish.NONE);
    }
    final Item snapped = Lockpicks.heldPick(player).getItem();
    Lockpicks.snap(player);
    LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICK_BROKEN);
    LockTamperEvents.TAMPERED
        .invoker()
        .onTampered(world, attempt.anchor(), LockTamper.SNAPPED, player);
    final Optional<PickTier> rating =
        Lockpicks.loadNext(player, snapped)
            ? Lockpicks.ratingOf(player.getMainHandStack())
            : Optional.empty();
    final Optional<PickTier> tier = PickTiers.of(lock.metal());
    if (rating.isEmpty() || tier.isEmpty()) {
      PuzzleAttempts.shared().close(player.getUuid());
      return new PuzzleStep(attempt, PickFinish.SNAPPED);
    }
    final PuzzleAttempt reloading =
        attempt.reloading(
            PuzzlePicking.difficulty(player, tier.get(), rating.get()),
            rating.get(),
            Lockpicks.conditionOf(player.getMainHandStack()));
    PuzzleAttempts.shared().replace(player.getUuid(), reloading);
    return new PuzzleStep(reloading, PickFinish.RELOADING);
  }
}
