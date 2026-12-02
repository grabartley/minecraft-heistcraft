package com.grahambartley.heistcraft.gate;

import com.grahambartley.heistcraft.block.PortcullisDoorBlock;
import com.grahambartley.heistcraft.block.entity.SlidingDoorBlockEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerTask;
import net.minecraft.server.world.ServerWorld;

public final class GateLeverCatchUp {

  private GateLeverCatchUp() {}

  public static void register() {
    ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register(
        (entity, world) -> {
          if (entity instanceof GateLeverBlockEntity) {
            later(world, () -> GateLeverStates.settle(world, entity.getPos()));
          } else if (entity instanceof SlidingDoorBlockEntity
              && entity.getCachedState().getBlock() instanceof PortcullisDoorBlock) {
            later(world, () -> GateLeverStates.settleLeversOf(world, entity.getPos()));
          }
        });
  }

  private static void later(final ServerWorld world, final Runnable action) {
    final MinecraftServer server = world.getServer();
    server.send(new ServerTask(server.getTicks(), action));
  }
}
