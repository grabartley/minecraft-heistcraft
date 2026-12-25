package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.TrapdoorLocks;
import com.grahambartley.heistcraft.menu.LockpickingScreenData;
import com.grahambartley.heistcraft.menu.LockpickingScreenFactory;
import com.grahambartley.heistcraft.menu.LockpickingScreenHandler;
import com.grahambartley.heistcraft.network.PickControlPayload;
import com.grahambartley.heistcraft.network.PickFeelPayload;
import com.grahambartley.heistcraft.passive.GhostPassives;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class PuzzlePicking {

  private PuzzlePicking() {}

  public static void register() {
    ServerPlayNetworking.registerGlobalReceiver(
        PickControlPayload.ID,
        (payload, context) -> context.server().execute(() -> steer(context.player(), payload)));
    ServerTickEvents.END_SERVER_TICK.register(PuzzlePicking::tick);
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> disconnected(handler.getPlayer()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> PuzzleAttempts.shared().clear());
  }

  static PuzzleDifficulty difficulty(
      final ServerPlayerEntity player, final PickTier tier, final PickTier rating) {
    final PuzzleDifficulty uncut = PuzzleDifficulty.of(tier, rating);
    return PuzzleEvents.DIFFICULTY
        .invoker()
        .ease(player, uncut)
        .withStrainLeft(GhostPassives.pickStrainLeft(player))
        .withStrainCutFrom(uncut);
  }

  public static boolean open(
      final ServerPlayerEntity player,
      final BlockPos anchor,
      final DoorLock lock,
      final PickTier tier) {
    final Optional<PickTier> rating = Lockpicks.ratingOf(player.getMainHandStack());
    if (rating.isEmpty() || PuzzleAttempts.shared().of(player.getUuid()).isPresent()) {
      return false;
    }
    final PuzzleAttempt attempt =
        PuzzleAttempt.starting(
            lock.id(),
            player.getServerWorld().getRegistryKey(),
            anchor,
            player.getPos(),
            PickPuzzles.generate(difficulty(player, tier, rating.get()), player.getRandom()),
            rating.get(),
            Lockpicks.conditionOf(player.getMainHandStack()),
            PickTargets.picksNeeded(player.getWorld(), anchor));
    final LockpickingScreenData data =
        new LockpickingScreenData(lock.metal(), attempt.shownStrain());
    if (player.openHandledScreen(new LockpickingScreenFactory(data)).isEmpty()) {
      return false;
    }
    return PuzzleAttempts.shared().open(player.getUuid(), attempt);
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

  public static void disconnected(final ServerPlayerEntity player) {
    final Optional<PuzzleAttempt> attempt = PuzzleAttempts.shared().of(player.getUuid());
    if (attempt.isPresent()) {
      PuzzleAttempts.shared().close(player.getUuid());
      PuzzleResolution.walkedOff(player, attempt.get());
    }
  }

  public static boolean easeStrain(final ServerPlayerEntity player, final int amount) {
    final Optional<PuzzleAttempt> attempt =
        PuzzleAttempts.shared().of(player.getUuid()).filter(open -> open.strain() > 0);
    attempt.ifPresent(
        open -> PuzzleAttempts.shared().replace(player.getUuid(), open.eased(amount)));
    return attempt.isPresent();
  }

  public static void steer(final ServerPlayerEntity player, final PickControlPayload payload) {
    if (!isOwnScreen(player, payload.syncId())
        || !(player.getWorld() instanceof ServerWorld world)) {
      return;
    }
    PuzzleAttempts.shared()
        .of(player.getUuid())
        .filter(attempt -> attempt.isIn(world))
        .ifPresent(
            attempt ->
                PuzzleAttempts.shared()
                    .replace(player.getUuid(), attempt.steer(payload.control())));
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
      PuzzleResolution.walkedOff(player, attempt);
      return;
    }
    final LockConfig locks =
        TrapdoorLocks.rulesFor(ServerConfigHolder.current(), world.getBlockState(attempt.anchor()));
    final Optional<DoorLock> lock =
        PickTargets.stillPickable(world, attempt.anchor(), attempt.lockId());
    final PickEnding ending =
        PickInterruption.of(
            Lockpicks.isRated(player.getMainHandStack(), attempt.rating()),
            attempt.strayedFrom(player.getPos(), PickAttempts.STRAY_ALLOWANCE),
            locks.locksEnabled() && locks.lockpickingEnabled() && locks.picking().minigameEnabled(),
            lock.isPresent());
    if (ending != PickEnding.CARRY_ON) {
      end(world, player, attempt, ending);
      return;
    }
    if (lock.filter(fitted -> PickTiers.isPickable(fitted.metal())).isEmpty()) {
      end(world, player, attempt, PickEnding.TAKEN_AWAY);
      return;
    }
    report(player, PuzzleResolution.work(world, player, attempt, lock.get()));
    PuzzleAttempts.shared()
        .of(player.getUuid())
        .ifPresent(
            worked -> easeStrain(player, PuzzleEvents.STRAINED.invoker().easing(player, worked)));
  }

  private static void report(final ServerPlayerEntity player, final PuzzleStep step) {
    if (ServerPlayNetworking.canSend(player, PickFeelPayload.ID)) {
      final PuzzleAttempt attempt = step.attempt();
      ServerPlayNetworking.send(
          player,
          new PickFeelPayload(
              attempt.turn(), attempt.shownStrain(), attempt.isStuck(), step.finish()));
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
