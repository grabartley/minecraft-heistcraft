package com.grahambartley.heistcraft.client.crew;

import com.grahambartley.heistcraft.crew.CrewMate;
import com.grahambartley.heistcraft.crew.CrewState;
import com.grahambartley.heistcraft.network.CrewSyncPayload;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public final class CrewClient {

  private static List<CrewMate> mates = List.of();
  private static Set<UUID> beside = Set.of();

  private CrewClient() {}

  public static void register() {
    ClientPlayConnectionEvents.DISCONNECT.register(
        (handler, client) -> client.execute(() -> receive(CrewSyncPayload.NO_CREW)));
  }

  public static void receive(final CrewSyncPayload payload) {
    mates = payload.mates();
    beside =
        mates.stream()
            .filter(mate -> mate.state() == CrewState.FINE)
            .map(CrewMate::id)
            .collect(Collectors.toUnmodifiableSet());
  }

  public static List<CrewMate> mates() {
    return mates;
  }

  public static boolean isMate(final UUID player) {
    return mates.stream().anyMatch(mate -> mate.id().equals(player));
  }

  public static boolean showsThroughWalls(final Entity entity) {
    return entity instanceof PlayerEntity && beside.contains(entity.getUuid());
  }
}
