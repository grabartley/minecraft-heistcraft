package com.grahambartley.heistcraft.lock;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LockTamperEvents {

  public static final Event<Tampered> TAMPERED =
      EventFactory.createArrayBacked(
          Tampered.class,
          listeners ->
              (world, anchor, tamper, player) -> {
                for (final Tampered listener : listeners) {
                  listener.onTampered(world, anchor, tamper, player);
                }
              });

  private LockTamperEvents() {}

  @FunctionalInterface
  public interface Tampered {

    void onTampered(
        ServerWorld world, BlockPos anchor, LockTamper tamper, ServerPlayerEntity player);
  }
}
