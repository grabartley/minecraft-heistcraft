package com.grahambartley.heistcraft.vault.body;

import com.grahambartley.heistcraft.passive.GhostPassives;
import com.grahambartley.heistcraft.stealth.TakedownEvents;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class BodyCatching {

  private BodyCatching() {}

  public static void register() {
    TakedownEvents.DROPPED.register(BodyCatching::tryCatch);
  }

  private static boolean tryCatch(final ServerPlayerEntity attacker, final LivingEntity target) {
    if (!attacker.isSneaking()
        || !(target instanceof CountingOrderEntity guard)
        || !guard.isGuard()
        || !GhostPassives.catchesBodies(attacker)) {
      return false;
    }
    guard.body().settle(attacker.getServerWorld());
    if (!BodyCarrying.canPickUp(attacker, guard)) {
      return false;
    }
    BodyCarrying.take(attacker, guard);
    return true;
  }
}
