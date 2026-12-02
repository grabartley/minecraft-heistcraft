package com.grahambartley.heistcraft.advancement;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorbellGetaways {

  private static final DoorbellGetaways SHARED = new DoorbellGetaways();

  private final Map<UUID, DoorbellGetaway> running = new ConcurrentHashMap<>();

  public static DoorbellGetaways shared() {
    return SHARED;
  }

  public static void register() {
    ServerTickEvents.END_SERVER_TICK.register(server -> SHARED.tick(server));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> SHARED.clear());
  }

  public void rung(final ServerWorld world, final BlockPos bell, final PlayerEntity presser) {
    if (presser instanceof ServerPlayerEntity player) {
      running.put(
          player.getUuid(),
          new DoorbellGetaway(world.getRegistryKey(), bell.toImmutable(), world.getTime()));
    }
  }

  public void clear() {
    running.clear();
  }

  private void tick(final MinecraftServer server) {
    if (running.isEmpty()) {
      return;
    }
    final long now = server.getOverworld().getTime();
    for (final UUID playerId : Set.copyOf(running.keySet())) {
      final ServerPlayerEntity player = server.getPlayerManager().getPlayer(playerId);
      final DoorbellGetaway getaway = running.get(playerId);
      if (player == null || getaway.isOverAt(now)) {
        running.remove(playerId);
      } else if (getaway.isEscapedBy(player.getWorld().getRegistryKey(), player.getPos())) {
        running.remove(playerId);
        ModCriteria.MILESTONE.trigger(player, DoorMilestone.DOORBELL_DITCHED);
      }
    }
  }
}
