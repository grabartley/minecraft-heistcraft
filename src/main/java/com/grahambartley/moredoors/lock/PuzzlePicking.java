package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.menu.LockpickingScreenData;
import com.grahambartley.moredoors.menu.LockpickingScreenFactory;
import com.grahambartley.moredoors.menu.LockpickingScreenHandler;
import com.grahambartley.moredoors.network.PickFeelPayload;
import com.grahambartley.moredoors.network.PickTensionPayload;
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
        PickTensionPayload.ID,
        (payload, context) -> context.server().execute(() -> feel(context.player(), payload)));
    ServerTickEvents.END_SERVER_TICK.register(PuzzlePicking::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> PuzzleAttempts.shared().clear());
  }

  public static boolean open(
      final ServerPlayerEntity player,
      final BlockPos anchor,
      final DoorLock lock,
      final PickTier tier) {
    if (PuzzleAttempts.shared().of(player.getUuid()).isPresent()) {
      return false;
    }
    final PuzzleDifficulty difficulty = PuzzleDifficulty.of(tier);
    if (player
        .openHandledScreen(
            new LockpickingScreenFactory(LockpickingScreenData.of(lock.metal(), difficulty)))
        .isEmpty()) {
      return false;
    }
    return PuzzleAttempts.shared()
        .open(
            player.getUuid(),
            PuzzleAttempt.starting(
                lock.id(),
                player.getServerWorld().getRegistryKey(),
                anchor,
                player.getPos(),
                PickPuzzles.generate(difficulty, player.getRandom())));
  }

  public static void abandoned(final ServerPlayerEntity player) {
    final Optional<PuzzleAttempt> attempt = PuzzleAttempts.shared().of(player.getUuid());
    if (attempt.isEmpty()
        || player.isRemoved()
        || !(player.getWorld() instanceof ServerWorld world)) {
      return;
    }
    PuzzleAttempts.shared().close(player.getUuid());
    PuzzleResolution.gaveUp(world, player, attempt.get(), PickEnding.ABANDONED);
  }

  public static void feel(final ServerPlayerEntity player, final PickTensionPayload payload) {
    if (!isOwnScreen(player, payload.syncId())) {
      return;
    }
    PuzzleAttempts.shared()
        .of(player.getUuid())
        .ifPresent(
            attempt ->
                PuzzleAttempts.shared()
                    .replace(
                        player.getUuid(),
                        attempt.with(
                            attempt.tension().movedTo(payload.position(), payload.held()))));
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
    if (!attempt.isIn(world)
        || !(player.currentScreenHandler instanceof LockpickingScreenHandler)) {
      PuzzleAttempts.shared().close(player.getUuid());
      player.closeHandledScreen();
      return;
    }
    final LockConfig locks = ServerConfigHolder.current().locks();
    final PickEnding ending =
        PickInterruption.of(
            Lockpicks.isLockpick(player.getMainHandStack()),
            attempt.strayedFrom(player.getPos(), PickAttempts.STRAY_ALLOWANCE),
            locks.locksEnabled() && locks.lockpickingEnabled() && locks.picking().minigameEnabled(),
            DoorLocks.stillLocked(world, attempt.anchor(), attempt.lockId()).isPresent());
    if (ending != PickEnding.CARRY_ON) {
      end(world, player, attempt, ending);
      return;
    }
    final Optional<DoorLock> lock =
        DoorLocks.stillLocked(world, attempt.anchor(), attempt.lockId());
    final Optional<PickTier> tier = lock.flatMap(fitted -> PickTiers.of(fitted.metal()));
    if (lock.isEmpty() || tier.isEmpty()) {
      end(world, player, attempt, PickEnding.TAKEN_AWAY);
      return;
    }
    final PuzzleAttempt worked =
        PuzzleResolution.work(world, player, attempt, lock.get(), tier.get());
    report(player, worked);
  }

  private static void report(final ServerPlayerEntity player, final PuzzleAttempt attempt) {
    if (PuzzleAttempts.shared().of(player.getUuid()).isPresent()
        && ServerPlayNetworking.canSend(player, PickFeelPayload.ID)) {
      ServerPlayNetworking.send(
          player,
          new PickFeelPayload(
              attempt.tension().held() ? attempt.feel() : PinFeel.COLD,
              attempt.tension().settleProgress(),
              attempt.pinsSet()));
    }
  }

  private static void end(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PuzzleAttempt attempt,
      final PickEnding ending) {
    PuzzleAttempts.shared().close(player.getUuid());
    player.closeHandledScreen();
    PuzzleResolution.gaveUp(world, player, attempt, ending);
  }

  private static boolean isOwnScreen(final ServerPlayerEntity player, final int syncId) {
    return player.currentScreenHandler instanceof LockpickingScreenHandler handler
        && handler.syncId == syncId;
  }
}
