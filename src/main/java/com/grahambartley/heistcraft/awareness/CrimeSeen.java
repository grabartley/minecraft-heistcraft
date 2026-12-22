package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.awareness.CrimeLog.Act;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

@FunctionalInterface
public interface CrimeSeen {

  Event<CrimeSeen> EVENT =
      EventFactory.createArrayBacked(
          CrimeSeen.class,
          listeners ->
              (world, witness, player, act) -> {
                for (final CrimeSeen listener : listeners) {
                  listener.onCrimeSeen(world, witness, player, act);
                }
              });

  void onCrimeSeen(ServerWorld world, LivingEntity witness, ServerPlayerEntity player, Act act);
}
