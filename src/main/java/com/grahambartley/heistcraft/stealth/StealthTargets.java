package com.grahambartley.heistcraft.stealth;

import com.grahambartley.heistcraft.stun.Stuns;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class StealthTargets {

  private StealthTargets() {}

  public static boolean creature(final Entity entity) {
    return entity instanceof MobEntity || entity instanceof PlayerEntity;
  }

  public static boolean mayStrike(final ServerPlayerEntity attacker, final Entity target) {
    if (!creature(target)
        || target == attacker
        || !target.isAlive()
        || !target.isAttackable()
        || target.isInvulnerable()) {
      return false;
    }
    return !(target instanceof PlayerEntity victim)
        || !victim.isCreative() && !victim.isSpectator() && attacker.shouldDamagePlayer(victim);
  }

  public static boolean maySubdue(final ServerPlayerEntity attacker, final Entity target) {
    return mayStrike(attacker, target) && !Stuns.isBoss(target);
  }
}
