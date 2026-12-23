package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.stun.Stuns;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class GuardLures {

  public static final double HEARD_WITHIN = 16.0;
  private static final long FORGOTTEN_AFTER_TICKS = 600L;
  private static final Map<UUID, VaultNoise.Heard> LURED = new ConcurrentHashMap<>();

  private GuardLures() {}

  public static void register() {
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> LURED.clear());
  }

  public static void lure(final ServerWorld world, final BlockPos pos) {
    lure(world, pos, HEARD_WITHIN);
  }

  public static void lure(final ServerWorld world, final BlockPos pos, final double within) {
    final VaultNoise.Heard heard = new VaultNoise.Heard(pos.toImmutable(), world.getTime());
    final var guards =
        world.getEntitiesByClass(
            CountingOrderEntity.class,
            new Box(pos).expand(within),
            guard ->
                guard.isAlive()
                    && !Stuns.isOut(guard)
                    && guard.squaredDistanceTo(pos.toCenterPos()) <= within * within);
    LURED.values().removeIf(old -> forgotten(old.tick(), heard.tick()));
    guards.forEach(guard -> LURED.put(guard.getUuid(), heard));
  }

  public static void forget(final CountingOrderEntity guard) {
    LURED.remove(guard.getUuid());
  }

  public static Optional<VaultNoise.Heard> of(final CountingOrderEntity guard) {
    final VaultNoise.Heard heard = LURED.get(guard.getUuid());
    if (heard == null) {
      return Optional.empty();
    }
    if (forgotten(heard.tick(), guard.getWorld().getTime())) {
      LURED.remove(guard.getUuid(), heard);
      return Optional.empty();
    }
    return Optional.of(heard);
  }

  static boolean forgotten(final long heardAt, final long now) {
    return now - heardAt > FORGOTTEN_AFTER_TICKS;
  }
}
