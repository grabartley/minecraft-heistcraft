package com.grahambartley.heistcraft.explosive;

import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

public final class GrenadeTargets {

  public enum Thrower {
    NONE_OR_SELF,
    ONLINE_PLAYER,
    OTHER_ENTITY,
    GONE
  }

  private GrenadeTargets() {}

  public static boolean affects(
      final ServerWorld world, @Nullable final UUID thrower, final PlayerEntity victim) {
    final boolean exempt = victim.isCreative() || victim.isSpectator();
    final boolean pvp = world.getServer().isPvpEnabled();
    if (thrower == null || thrower.equals(victim.getUuid())) {
      return affects(exempt, Thrower.NONE_OR_SELF, false, pvp);
    }
    final PlayerEntity owner = world.getServer().getPlayerManager().getPlayer(thrower);
    if (owner != null) {
      return affects(exempt, Thrower.ONLINE_PLAYER, owner.shouldDamagePlayer(victim), pvp);
    }
    final Thrower kind = world.getEntity(thrower) != null ? Thrower.OTHER_ENTITY : Thrower.GONE;
    return affects(exempt, kind, false, pvp);
  }

  public static boolean affects(
      final boolean exempt, final Thrower thrower, final boolean ownerMayHurt, final boolean pvp) {
    if (exempt) {
      return false;
    }
    return switch (thrower) {
      case NONE_OR_SELF, OTHER_ENTITY -> true;
      case ONLINE_PLAYER -> ownerMayHurt;
      case GONE -> pvp;
    };
  }
}
