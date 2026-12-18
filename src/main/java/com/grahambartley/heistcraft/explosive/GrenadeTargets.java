package com.grahambartley.heistcraft.explosive;

import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

public final class GrenadeTargets {

  private GrenadeTargets() {}

  public static boolean affects(
      final ServerWorld world, @Nullable final UUID thrower, final PlayerEntity victim) {
    if (victim.isCreative() || victim.isSpectator()) {
      return false;
    }
    if (thrower == null || thrower.equals(victim.getUuid())) {
      return true;
    }
    final PlayerEntity owner = world.getServer().getPlayerManager().getPlayer(thrower);
    if (owner != null) {
      return owner.shouldDamagePlayer(victim);
    }
    return world.getEntity(thrower) != null || world.getServer().isPvpEnabled();
  }
}
