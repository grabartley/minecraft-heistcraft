package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.config.PickDurations;
import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockFeedback;
import com.grahambartley.heistcraft.lock.LockOutcome;
import com.grahambartley.heistcraft.lock.LockTamper;
import com.grahambartley.heistcraft.lock.LockTamperEvents;
import com.grahambartley.heistcraft.lock.TrapdoorLocks;
import com.grahambartley.heistcraft.passive.GhostPassives;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class PickAttempts {

  public static final double STRAY_ALLOWANCE = 2.0;
  public static final int SCRAPE_EVERY_TICKS = 11;

  private static final PickAttempts SHARED = new PickAttempts();

  private final Map<UUID, PickAttempt> attempts = new ConcurrentHashMap<>();

  public static PickAttempts shared() {
    return SHARED;
  }

  public boolean isPickingAt(final UUID playerId, final BlockPos anchor) {
    return of(playerId).filter(attempt -> attempt.anchor().equals(anchor)).isPresent();
  }

  public Optional<PickAttempt> of(final UUID playerId) {
    return playerId == null ? Optional.empty() : Optional.ofNullable(attempts.get(playerId));
  }

  public Set<UUID> pickers() {
    return Set.copyOf(attempts.keySet());
  }

  public void clear() {
    attempts.clear();
  }

  public boolean start(
      final PlayerEntity player,
      final BlockPos anchor,
      final DoorLock lock,
      final PickDurations durations) {
    final Optional<PickTier> tier = PickTiers.of(lock.metal());
    if (player == null || tier.isEmpty() || attempts.containsKey(player.getUuid())) {
      return false;
    }
    attempts.put(
        player.getUuid(),
        PickAttempt.starting(
            lock.id(),
            player.getWorld().getRegistryKey(),
            anchor,
            player.getPos(),
            ticksToPick(player, anchor, durations.ticksFor(tier.get()))));
    return true;
  }

  private static int ticksToPick(
      final PlayerEntity player, final BlockPos anchor, final int ticksPerPick) {
    final int usual = ticksPerPick * PickTargets.picksNeeded(player.getWorld(), anchor);
    return Math.max(1, (int) Math.round(usual * GhostPassives.pickStrainLeft(player)));
  }

  public void tick(final MinecraftServer server) {
    for (final UUID playerId : Set.copyOf(attempts.keySet())) {
      final ServerPlayerEntity player = server.getPlayerManager().getPlayer(playerId);
      if (player == null) {
        attempts.remove(playerId);
      } else {
        advance(player);
      }
    }
  }

  void advance(final ServerPlayerEntity player) {
    final PickAttempt attempt = attempts.get(player.getUuid());
    if (attempt == null || !(player.getWorld() instanceof ServerWorld world)) {
      return;
    }

    if (!attempt.isIn(world)) {
      attempts.remove(player.getUuid());
      return;
    }
    final LockConfig locks =
        TrapdoorLocks.rulesFor(ServerConfigHolder.current(), world.getBlockState(attempt.anchor()));
    final Optional<DoorLock> carrying =
        PickTargets.stillPickable(world, attempt.anchor(), attempt.lockId());
    final PickEnding ending =
        PickInterruption.of(
            Lockpicks.isLockpick(player.getMainHandStack()),
            attempt.strayedFrom(player.getPos(), STRAY_ALLOWANCE),
            locks.locksEnabled() && locks.lockpickingEnabled(),
            carrying.isPresent());
    if (ending != PickEnding.CARRY_ON) {
      giveUp(world, player, attempt, ending);
      return;
    }

    final PickAttempt advanced = attempt.advanced();
    if (!advanced.isComplete()) {
      attempts.put(player.getUuid(), advanced);
      if (advanced.percent() != attempt.percent()) {
        LockFeedback.progress(player, advanced.percent());
      }
      if (advanced.elapsedTicks() % SCRAPE_EVERY_TICKS == 0) {
        LockFeedback.scrape(world, attempt.anchor(), player);
      }
      return;
    }

    attempts.remove(player.getUuid());
    LockFeedback.give(world, attempt.anchor(), player, LockOutcome.PICKED);
    PickTargets.sprung(world, attempt.anchor(), carrying.orElseThrow(), player);
  }

  private void giveUp(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final PickAttempt attempt,
      final PickEnding ending) {
    attempts.remove(player.getUuid());
    final boolean broke =
        ending == PickEnding.ABANDONED && Lockpicks.chip(player, PickWear.LETTING_GO);
    LockFeedback.give(
        world,
        attempt.anchor(),
        player,
        broke ? LockOutcome.PICK_BROKEN : LockOutcome.PICK_GIVEN_UP);
    if (ending == PickEnding.ABANDONED) {
      LockTamperEvents.TAMPERED
          .invoker()
          .onTampered(
              world, attempt.anchor(), broke ? LockTamper.SNAPPED : LockTamper.GAVE_UP, player);
    }
  }
}
