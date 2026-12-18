package com.grahambartley.heistcraft.client.plan;

import com.grahambartley.heistcraft.network.GuardMarksPayload;
import java.util.Set;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.entity.Entity;

public final class MarkedGuards {

  private static Set<Integer> marked = Set.of();

  private MarkedGuards() {}

  public static void register() {
    ClientPlayConnectionEvents.DISCONNECT.register(
        (handler, client) -> client.execute(() -> receive(new GuardMarksPayload(Set.of()))));
  }

  public static void receive(final GuardMarksPayload payload) {
    marked = Set.copyOf(payload.entityIds());
  }

  public static boolean isMarked(final Entity entity) {
    return marked.contains(entity.getId());
  }
}
