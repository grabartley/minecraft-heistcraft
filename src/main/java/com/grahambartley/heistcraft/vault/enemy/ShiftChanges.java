package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.hearing.HeardNoises;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.roll.InteriorRoll;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.awareness.api.AwarenessSearchGoal;
import com.grahambartley.shared.awareness.api.Watcher;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class ShiftChanges {

  private static final Map<RegistryKey<World>, ShiftClock> CLOCKS = new HashMap<>();

  private ShiftChanges() {}

  static void register() {
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> CLOCKS.clear());
  }

  public static long nextAt(final World world) {
    return ShiftClock.next(world.getTimeOfDay());
  }

  public static void tick(final ServerWorld world) {
    clockOf(world).tick(world.getTime(), world.getTimeOfDay());
  }

  public static void second(final ServerWorld world, final VaultSite site) {
    clockOf(world)
        .running(world.getTime())
        .filter(change -> change.at(world.getTime()) != ShiftBreak.Phase.WALK_BACK)
        .filter(change -> takesPart(site, change) && isAnyoneNear(world, site))
        .ifPresent(change -> begin(world, site, change));
  }

  private static ShiftClock clockOf(final ServerWorld world) {
    return CLOCKS.computeIfAbsent(world.getRegistryKey(), key -> new ShiftClock());
  }

  private static boolean takesPart(final VaultSite site, final ShiftBreak change) {
    return site.run().garrisoned()
        && !site.run().band().atLeast(HeatBand.ALARM)
        && !site.run().shiftTurns().tookPartIn(change.startedAt());
  }

  private static boolean isAnyoneNear(final ServerWorld world, final VaultSite site) {
    return world.getPlayers().stream().anyMatch(player -> site.nearby(player.getBlockPos()));
  }

  private static void begin(
      final ServerWorld world, final VaultSite site, final ShiftBreak change) {
    final long seed = InteriorRoll.seed(world.getSeed(), site.key(), site.runs());
    final List<BlockPos> leaving =
        ShiftHalves.of(VaultGarrison.guardPosts(site), seed)
            .leavingAfter(site.run().shiftTurns().taken());
    VaultSites.of(world).updateRun(site.key(), run -> run.withShiftChanged(change.startedAt()));
    for (final CountingOrderEntity guard : VaultGarrison.enemies(world, site)) {
      guard.cutShiftBreakShort();
      if (leaving.contains(guard.post()) && isFree(world, guard)) {
        guard.takeShiftBreak(change);
      }
    }
  }

  private static boolean isFree(final ServerWorld world, final CountingOrderEntity guard) {
    return guard.isAlive()
        && !guard.isLying()
        && guard.bountyParty().isEmpty()
        && guard.getTarget() == null
        && HeardNoises.of(guard).isEmpty()
        && !isAlertedOrSearching(world, guard)
        && guard
            .goals()
            .filter(PrioritizedGoal::isRunning)
            .map(PrioritizedGoal::getGoal)
            .noneMatch(ShiftChanges::isBusy);
  }

  private static boolean isAlertedOrSearching(
      final ServerWorld world, final CountingOrderEntity guard) {
    final Watcher watcher = Watcher.of(guard);
    return HeistWatchers.CHANNEL.playersIn(watcher, world).stream()
        .anyMatch(
            player -> guard.alertedTo(player) || HeistWatchers.CHANNEL.searches(watcher, player));
  }

  private static boolean isBusy(final Goal goal) {
    return goal instanceof AwarenessSearchGoal
        || goal instanceof RingBellGoal
        || goal instanceof WalkToNoiseGoal
        || goal instanceof RunToShotGoal;
  }
}
