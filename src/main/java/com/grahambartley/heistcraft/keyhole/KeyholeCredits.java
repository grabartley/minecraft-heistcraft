package com.grahambartley.heistcraft.keyhole;

import com.grahambartley.heistcraft.advancement.DoorMilestone;
import com.grahambartley.heistcraft.advancement.ModCriteria;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class KeyholeCredits {

  public static final int WINDOW_TICKS = 40;
  public static final int REACH = 32;

  private static final KeyholeCredits SHARED = new KeyholeCredits();

  private final Map<UUID, Use> uses = new ConcurrentHashMap<>();

  public static KeyholeCredits shared() {
    return SHARED;
  }

  public void used(final ServerWorld world, final BlockPos pos, final PlayerEntity player) {
    record(player.getUuid(), world.getRegistryKey(), pos, world.getTime());
  }

  public void doorOpened(final ServerWorld world, final BlockPos door) {
    for (final UUID id : creditFor(world.getRegistryKey(), door, world.getTime())) {
      final ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(id);
      if (player != null) {
        ModCriteria.MILESTONE.trigger(player, DoorMilestone.KEYHOLE_DOOR_OPENED);
      }
    }
  }

  public void clear() {
    uses.clear();
  }

  void record(
      final UUID player, final RegistryKey<World> world, final BlockPos pos, final long tick) {
    uses.put(player, new Use(world, pos.toImmutable(), tick));
  }

  Set<UUID> creditFor(final RegistryKey<World> world, final BlockPos door, final long now) {
    uses.values().removeIf(use -> now - use.tick() > WINDOW_TICKS);
    return uses.entrySet().stream()
        .filter(entry -> entry.getValue().reaches(world, door))
        .map(Map.Entry::getKey)
        .collect(Collectors.toSet());
  }

  private record Use(RegistryKey<World> world, BlockPos pos, long tick) {

    private boolean reaches(final RegistryKey<World> doorWorld, final BlockPos door) {
      return world.equals(doorWorld) && pos.getSquaredDistance(door) <= (double) REACH * REACH;
    }
  }
}
