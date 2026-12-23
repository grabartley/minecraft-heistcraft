package com.grahambartley.heistcraft.stealth;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Sightings {

  private final Map<UUID, Map<UUID, Long>> lastSeen = new HashMap<>();

  public void saw(final UUID creature, final UUID player, final long now) {
    lastSeen.computeIfAbsent(player, key -> new HashMap<>()).put(creature, now);
  }

  public boolean sawLately(final UUID creature, final UUID player, final long now) {
    final Long seen = lastSeen.getOrDefault(player, Map.of()).get(creature);
    return seen != null && !UnawareRules.forgotten(seen, now);
  }

  public void prune(final long now) {
    lastSeen
        .values()
        .forEach(seen -> seen.values().removeIf(at -> UnawareRules.forgotten(at, now)));
    lastSeen.values().removeIf(Map::isEmpty);
  }

  public void forgetCreature(final UUID creature) {
    lastSeen.values().forEach(seen -> seen.remove(creature));
  }

  public void forgetPlayer(final UUID player) {
    lastSeen.remove(player);
    forgetCreature(player);
  }

  public void clear() {
    lastSeen.clear();
  }

  public boolean isEmpty() {
    return lastSeen.isEmpty();
  }
}
