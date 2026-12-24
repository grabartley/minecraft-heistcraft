package com.grahambartley.heistcraft.vault.body;

import com.grahambartley.heistcraft.awareness.GuardSight;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.awareness.api.AwarenessChannel;
import com.grahambartley.shared.gore.api.GoreEvents;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class BloodTraces {

  static final long FRESH_TICKS = 1200L;
  private static final double SEEN_WITHIN = 8.0;
  private static final double ABOVE_FLOOR = 0.1;
  private static final Map<RegistryKey<World>, Map<BlockPos, Stain>> FRESH = new HashMap<>();

  private BloodTraces() {}

  public static void register() {
    GoreEvents.SPRAY.register(
        (victim, source, spray) -> {
          spray.ifPresent(shown -> spill(victim, source.getAttacker()));
          return spray;
        });
    GoreEvents.BLEED_PULSE.register(
        victim -> {
          spill(victim, null);
          return false;
        });
    ServerTickEvents.END_WORLD_TICK.register(BloodTraces::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> FRESH.clear());
  }

  public static void spill(final LivingEntity victim, @Nullable final Entity attacker) {
    final BlockPos at = victim.getBlockPos();
    if (victim.getWorld() instanceof ServerWorld world
        && VaultSites.of(world).activeAt(at).isPresent()) {
      FRESH
          .computeIfAbsent(world.getRegistryKey(), key -> new HashMap<>())
          .put(at, new Stain(world.getTime(), whoseDoing(victim, attacker)));
    }
  }

  private static Optional<UUID> whoseDoing(
      final LivingEntity victim, @Nullable final Entity attacker) {
    if (attacker instanceof ServerPlayerEntity player) {
      return Optional.of(player.getUuid());
    }
    return switch (victim) {
      case ServerPlayerEntity player -> Optional.of(player.getUuid());
      case CountingOrderEntity member -> member.body().hurtBy();
      default -> Optional.empty();
    };
  }

  static boolean fresh(final long spilledAt, final long now) {
    return now - spilledAt < FRESH_TICKS;
  }

  private static void tick(final ServerWorld world) {
    final Map<BlockPos, Stain> traces = FRESH.get(world.getRegistryKey());
    if (traces == null || world.getTime() % AwarenessChannel.SCAN_INTERVAL_TICKS != 0) {
      return;
    }
    traces.values().removeIf(stain -> !fresh(stain.spilledAt(), world.getTime()));
    Map.copyOf(traces).forEach((at, stain) -> look(world, at, stain));
  }

  private static void look(final ServerWorld world, final BlockPos at, final Stain stain) {
    final Vec3d mark = Vec3d.ofBottomCenter(at).add(0.0, ABOVE_FLOOR, 0.0);
    VaultSites.of(world)
        .activeAt(at)
        .filter(site -> !site.run().band().atLeast(HeatBand.STIRRING))
        .flatMap(site -> GuardSight.whoSees(world, mark, SEEN_WITHIN))
        .ifPresent(
            guard -> {
              guard.witnessedCrime();
              VaultHeat.raiseToBandAt(
                  world, at, HeatBand.STIRRING, HeatSource.BLOOD.by(stain.spilledBy()));
            });
  }

  private record Stain(long spilledAt, Optional<UUID> spilledBy) {}
}
