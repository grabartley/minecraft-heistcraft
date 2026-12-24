package com.grahambartley.heistcraft.jam;

import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class JamEvents {

  @FunctionalInterface
  public interface FieldChanged {
    void onFieldChanged(ServerWorld world, JamField field);
  }

  @FunctionalInterface
  public interface LampOut {
    void onLampOut(ServerWorld world, BlockPos lamp, Optional<UUID> jammer);
  }

  public static final Event<FieldChanged> CHANGED =
      EventFactory.createArrayBacked(
          FieldChanged.class,
          listeners ->
              (world, field) -> {
                for (final FieldChanged listener : listeners) {
                  listener.onFieldChanged(world, field);
                }
              });

  public static final Event<LampOut> LAMP_OUT =
      EventFactory.createArrayBacked(
          LampOut.class,
          listeners ->
              (world, lamp, jammer) -> {
                for (final LampOut listener : listeners) {
                  listener.onLampOut(world, lamp, jammer);
                }
              });

  private JamEvents() {}
}
