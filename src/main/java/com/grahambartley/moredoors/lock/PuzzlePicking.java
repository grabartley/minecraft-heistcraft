package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.menu.LockpickingScreenData;
import com.grahambartley.moredoors.menu.LockpickingScreenFactory;
import com.grahambartley.moredoors.menu.LockpickingScreenHandler;
import com.grahambartley.moredoors.network.PickPinPayload;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class PuzzlePicking {

  private PuzzlePicking() {}

  public static void register() {
    ServerPlayNetworking.registerGlobalReceiver(
        PickPinPayload.ID,
        (payload, context) -> context.server().execute(() -> submit(context.player(), payload)));
    ServerTickEvents.END_SERVER_TICK.register(PuzzlePicking::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> PuzzleAttempts.shared().clear());
  }

  public static boolean open(
      final ServerPlayerEntity player,
      final BlockPos anchor,
      final DoorLock lock,
      final PickTier tier) {
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(tier);
    final PuzzleAttempt attempt =
        PuzzleAttempt.starting(
            lock.id(), anchor, PickPuzzles.generate(difficulty, player.getRandom()));
    if (!PuzzleAttempts.shared().open(player.getUuid(), attempt)) {
      return false;
    }
    player.openHandledScreen(
        new LockpickingScreenFactory(LockpickingScreenData.of(lock.metal(), difficulty)));
    return true;
  }

  public static void abandoned(final ServerPlayerEntity player) {
    final Optional<PuzzleAttempt> attempt = PuzzleAttempts.shared().of(player.getUuid());
    if (attempt.isEmpty() || !(player.getWorld() instanceof ServerWorld world)) {
      return;
    }
    PuzzleAttempts.shared().close(player.getUuid());
    final boolean broke =
        PickBreakage.breaks(
                ServerConfigHolder.current().locks().picking().breakChance(),
                world.getRandom().nextDouble())
            && Lockpicks.breakOne(player);
    LockFeedback.give(
        world,
        attempt.get().anchor(),
        player,
        broke ? LockOutcome.PICK_BROKEN : LockOutcome.PICK_GIVEN_UP);
  }

  public static void submit(final ServerPlayerEntity player, final PickPinPayload payload) {
    if (!(player.getWorld() instanceof ServerWorld world) || !isOwnScreen(player, payload)) {
      return;
    }
    final Optional<PuzzleAttempt> open = PuzzleAttempts.shared().of(player.getUuid());
    if (open.isEmpty() || !open.get().canSubmitAt(world.getTime())) {
      return;
    }
    final PuzzleAttempt attempt = open.get().submittedAt(world.getTime());
    final Optional<DoorLock> lock = lockUnder(world, attempt);
    if (lock.isEmpty()) {
      giveUp(world, player, attempt, LockOutcome.PICK_GIVEN_UP);
      return;
    }
    resolve(world, player, attempt, lock.get(), attempt.judge(payload.pin(), payload.position()));
  }

  private static void resolve(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final DoorLock lock,
      final PinOutcome outcome) {
    switch (outcome) {
      case SET -> {
        PuzzleAttempts.shared().replace(player.getUuid(), attempt.advanced());
        PuzzleProgress.report(player, attempt.advanced().pinsSet(), PinOutcome.SET);
        LockFeedback.scrape(world, attempt.anchor());
      }
      case SOLVED -> {
        PuzzleAttempts.shared().close(player.getUuid());
        PuzzleProgress.report(player, attempt.puzzle().pins(), PinOutcome.SOLVED);
        player.closeHandledScreen();
        DoorLocks.put(world, attempt.anchor(), lock.toggled());
        com.grahambartley.moredoors.door.DoorPowerSettling.settle(world, attempt.anchor());
        LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICKED);
      }
      case BINDING -> binding(world, player, attempt);
    }
  }

  private static void binding(
      final ServerWorld world, final ServerPlayerEntity player, final PuzzleAttempt attempt) {
    final LockConfig locks = ServerConfigHolder.current().locks();
    final boolean broke =
        PickBreakage.breaks(locks.picking().breakChance(), world.getRandom().nextDouble())
            && Lockpicks.breakOne(player);
    if (broke) {
      PuzzleAttempts.shared().close(player.getUuid());
      PuzzleProgress.report(player, attempt.pinsSet(), PinOutcome.BINDING);
      player.closeHandledScreen();
      LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICK_BROKEN);
      return;
    }
    PuzzleAttempts.shared().replace(player.getUuid(), attempt);
    PuzzleProgress.report(player, attempt.pinsSet(), PinOutcome.BINDING);
    LockFeedback.scrape(world, attempt.anchor());
  }

  static void tick(final MinecraftServer server) {
    for (final UUID playerId : Set.copyOf(PuzzleAttempts.shared().pickers())) {
      final ServerPlayerEntity player = server.getPlayerManager().getPlayer(playerId);
      if (player == null) {
        PuzzleAttempts.shared().close(playerId);
      } else {
        check(player);
      }
    }
  }

  private static void check(final ServerPlayerEntity player) {
    final Optional<PuzzleAttempt> open = PuzzleAttempts.shared().of(player.getUuid());
    if (open.isEmpty() || !(player.getWorld() instanceof ServerWorld world)) {
      return;
    }
    final PuzzleAttempt attempt = open.get();
    final LockConfig locks = ServerConfigHolder.current().locks();
    final PickEnding ending =
        PickInterruption.of(
            Lockpicks.isLockpick(player.getMainHandStack()),
            false,
            locks.locksEnabled() && locks.lockpickingEnabled() && locks.picking().minigameEnabled(),
            lockUnder(world, attempt).isPresent());
    if (ending == PickEnding.CARRY_ON) {
      return;
    }
    giveUp(world, player, attempt, LockOutcome.PICK_GIVEN_UP);
  }

  private static void giveUp(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final LockOutcome outcome) {
    PuzzleAttempts.shared().close(player.getUuid());
    player.closeHandledScreen();
    LockFeedback.give(world, attempt.anchor(), player, outcome);
  }

  private static Optional<DoorLock> lockUnder(
      final ServerWorld world, final PuzzleAttempt attempt) {
    return DoorLocks.store(world)
        .get(attempt.anchor())
        .filter(lock -> lock.id().equals(attempt.lockId()) && lock.locked());
  }

  private static boolean isOwnScreen(
      final ServerPlayerEntity player, final PickPinPayload payload) {
    return player.currentScreenHandler instanceof LockpickingScreenHandler handler
        && handler.syncId == payload.syncId();
  }
}
