package com.grahambartley.heistcraft.hearing;

import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class HeardNoises {

  public static final double LURED_WITHIN = 16.0;
  static final long GUARD_REMEMBERS_TICKS = 600L;
  static final long OTHERS_REMEMBER_TICKS = 2400L;
  private static final Map<UUID, HeardNoise> HEARD = new ConcurrentHashMap<>();

  private HeardNoises() {}

  public static void register() {
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> HEARD.clear());
  }

  public static void lureGuards(final ServerWorld world, final BlockPos pos) {
    lureGuards(world, pos, LURED_WITHIN);
  }

  public static void lureGuards(final ServerWorld world, final BlockPos pos, final double heardAt) {
    final double within = RainCover.heardAt(world, pos, heardAt);
    tell(
        world.getEntitiesByClass(
            CountingOrderEntity.class,
            new Box(pos).expand(within),
            guard ->
                guard.isAlive()
                    && !Stuns.isOut(guard)
                    && guard.squaredDistanceTo(pos.toCenterPos()) <= within * within),
        HeardNoise.noise(pos, world.getTime()));
  }

  public static void tell(final Collection<? extends MobEntity> mobs, final HeardNoise heard) {
    HEARD.values().removeIf(old -> forgotten(old.tick(), heard.tick(), OTHERS_REMEMBER_TICKS));
    mobs.forEach(mob -> HEARD.merge(mob.getUuid(), heard, HeardNoise::orShotAtOnce));
  }

  public static void forget(final MobEntity mob) {
    HEARD.remove(mob.getUuid());
  }

  public static Optional<HeardNoise> of(final MobEntity mob) {
    final HeardNoise heard = HEARD.get(mob.getUuid());
    if (heard == null) {
      return Optional.empty();
    }
    if (forgotten(heard.tick(), mob.getWorld().getTime(), remembersFor(mob))) {
      HEARD.remove(mob.getUuid(), heard);
      return Optional.empty();
    }
    return Optional.of(heard);
  }

  public static Optional<HeardNoise> gunshotWithin(final MobEntity mob, final int ticks) {
    return of(mob).filter(heard -> heard.isGunshotWithin(mob.getWorld().getTime(), ticks));
  }

  private static long remembersFor(final MobEntity mob) {
    return mob instanceof CountingOrderEntity ? GUARD_REMEMBERS_TICKS : OTHERS_REMEMBER_TICKS;
  }

  static boolean forgotten(final long heardAt, final long now, final long remembered) {
    return now - heardAt > remembered;
  }
}
