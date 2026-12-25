package com.grahambartley.heistcraft.stealth;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class TakedownEvents {

  public static final Event<Dropped> DROPPED =
      EventFactory.createArrayBacked(
          Dropped.class,
          listeners ->
              (attacker, target) -> {
                for (final Dropped listener : listeners) {
                  if (listener.isCaught(attacker, target)) {
                    return true;
                  }
                }
                return false;
              });

  private TakedownEvents() {}

  @FunctionalInterface
  public interface Dropped {
    boolean isCaught(ServerPlayerEntity attacker, LivingEntity target);
  }
}
