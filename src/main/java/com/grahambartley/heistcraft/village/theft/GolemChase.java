package com.grahambartley.heistcraft.village.theft;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;

final class GolemChase {

  static final int TICKS = 1200;
  static final double ESCAPED_AT = 64.0;

  private final RegistryKey<World> world;
  private final Village village;
  private final UUID player;
  private final Set<UUID> golems = new HashSet<>();
  private long ends;
  private boolean told;

  GolemChase(
      final RegistryKey<World> world, final Village village, final UUID player, final long now) {
    this.world = world;
    this.village = village;
    this.player = player;
    restart(now);
  }

  void restart(final long now) {
    ends = now + TICKS;
  }

  boolean isFor(final RegistryKey<World> where, final Village whose, final UUID whom) {
    return world.equals(where) && village.key() == whose.key() && player.equals(whom);
  }

  boolean isOver(final long now) {
    return now >= ends;
  }

  boolean isEscapedBy(final Position runner) {
    return village.distanceTo(runner) >= ESCAPED_AT;
  }

  boolean tellOnce() {
    final boolean first = !told;
    told = true;
    return first;
  }

  RegistryKey<World> world() {
    return world;
  }

  Village village() {
    return village;
  }

  UUID player() {
    return player;
  }

  Set<UUID> golems() {
    return golems;
  }
}
