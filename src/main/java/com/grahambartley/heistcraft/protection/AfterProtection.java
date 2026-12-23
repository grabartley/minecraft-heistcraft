package com.grahambartley.heistcraft.protection;

import com.grahambartley.heistcraft.HeistCraft;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.util.Identifier;

public final class AfterProtection {

  public static final Identifier PHASE = Identifier.of(HeistCraft.MOD_ID, "after_protection");

  private AfterProtection() {}

  public static <T> void register(final Event<T> event, final T listener) {
    event.addPhaseOrdering(Event.DEFAULT_PHASE, PHASE);
    event.register(PHASE, listener);
  }

  public static void onDamage(final ServerLivingEntityEvents.AllowDamage listener) {
    register(ServerLivingEntityEvents.ALLOW_DAMAGE, listener);
  }
}
