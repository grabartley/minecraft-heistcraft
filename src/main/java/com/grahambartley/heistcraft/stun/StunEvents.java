package com.grahambartley.heistcraft.stun;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.mob.MobEntity;

public final class StunEvents {

  public static final Event<Stunned> SLEPT = event();
  public static final Event<Stunned> BLINDED = event();
  public static final Event<Stunned> KNOCKED_OUT = event();

  private StunEvents() {}

  private static Event<Stunned> event() {
    return EventFactory.createArrayBacked(
        Stunned.class,
        listeners ->
            mob -> {
              for (final Stunned listener : listeners) {
                listener.onStunned(mob);
              }
            });
  }

  @FunctionalInterface
  public interface Stunned {
    void onStunned(MobEntity mob);
  }
}
