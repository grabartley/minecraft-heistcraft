package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.network.DoorLockSyncPayload;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorLockBroadcaster {

  public static final int MOST_ENTRIES_IN_ONE_PACKET = 4096;

  private static final DoorLockBroadcaster SHARED = playNetworking();

  private final BiConsumer<ServerPlayerEntity, DoorLockSyncPayload> sender;

  public DoorLockBroadcaster(final BiConsumer<ServerPlayerEntity, DoorLockSyncPayload> sender) {
    this.sender = sender;
  }

  public static DoorLockBroadcaster playNetworking() {
    return new DoorLockBroadcaster(
        (player, payload) -> {
          if (ServerPlayNetworking.canSend(player, DoorLockSyncPayload.ID)) {
            ServerPlayNetworking.send(player, payload);
          }
        });
  }

  public static DoorLockBroadcaster shared() {
    return SHARED;
  }

  public void lockChanged(
      final ServerWorld world, final BlockPos anchor, final Optional<DoorLock> lock) {
    final DoorLockSyncPayload payload =
        DoorLockSyncPayload.delta(new DoorLockEntry(anchor, lock.orElse(null)));
    for (final ServerPlayerEntity player : world.getPlayers()) {
      sender.accept(player, payload);
    }
  }

  public void sendSnapshot(final ServerPlayerEntity player) {
    if (!(player.getWorld() instanceof ServerWorld world)) {
      return;
    }
    sender.accept(player, DoorLockSyncPayload.snapshot(entriesOf(DoorLocks.all(world))));
  }

  static List<DoorLockEntry> entriesOf(final Map<BlockPos, DoorLock> locks) {
    if (locks.size() > MOST_ENTRIES_IN_ONE_PACKET) {
      MoreDoors.LOGGER.warn(
          "This world holds {} locks, so only the first {} are drawn for players",
          locks.size(),
          MOST_ENTRIES_IN_ONE_PACKET);
    }
    return locks.entrySet().stream()
        .map(entry -> new DoorLockEntry(entry.getKey(), entry.getValue()))
        .limit(MOST_ENTRIES_IN_ONE_PACKET)
        .toList();
  }
}
