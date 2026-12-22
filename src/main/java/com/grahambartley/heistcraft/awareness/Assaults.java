package com.grahambartley.heistcraft.awareness;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.entity.LivingEntity;

final class Assaults {

  static final int BLAMED_FOR_TICKS = 100;

  private static final Map<LivingEntity, Assault> LATEST = new WeakHashMap<>();

  private Assaults() {}

  static void remember(final LivingEntity victim, final UUID player) {
    LATEST.put(victim, new Assault(player, victim.getWorld().getTime()));
  }

  static Optional<UUID> takeBlame(final LivingEntity victim) {
    return Optional.ofNullable(LATEST.remove(victim))
        .filter(assault -> assault.isRecent(victim.getWorld().getTime()))
        .map(Assault::player);
  }

  record Assault(UUID player, long tick) {

    boolean isRecent(final long now) {
      return now - tick <= BLAMED_FOR_TICKS;
    }
  }
}
