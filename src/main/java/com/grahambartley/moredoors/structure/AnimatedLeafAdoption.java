package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.block.AnimatedLeafDoorBlock;
import com.grahambartley.moredoors.block.entity.MovingDoorBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

public final class AnimatedLeafAdoption {

  private AnimatedLeafAdoption() {}

  public static void register() {
    final List<Pending> waiting = new ArrayList<>();
    ServerChunkEvents.CHUNK_LOAD.register((world, chunk) -> waiting.addAll(found(world, chunk)));
    ServerTickEvents.END_WORLD_TICK.register(
        world -> {
          final List<Pending> due = waiting.stream().filter(it -> it.world() == world).toList();
          waiting.removeAll(due);
          due.forEach(it -> adopt(world, it.structure()));
        });
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> waiting.clear());
  }

  private record Pending(ServerWorld world, DoorStructure structure) {}

  private static List<Pending> found(final ServerWorld world, final WorldChunk chunk) {
    final ChunkPos here = chunk.getPos();
    final List<Pending> found = new ArrayList<>();
    DoorStructures.store(world)
        .snapshot()
        .forEach(
            (pos, link) -> {
              if (link instanceof DoorStructureLink.Controller controller
                  && new ChunkPos(controller.structure().origin()).equals(here)) {
                found.add(new Pending(world, controller.structure()));
              }
            });
    return found;
  }

  public static void adopt(final ServerWorld world, final DoorStructure structure) {
    if (world.getBlockState(structure.origin()).getBlock() instanceof AnimatedLeafDoorBlock
        && world.getBlockEntity(structure.origin()) instanceof MovingDoorBlockEntity entity
        && entity.structure().isEmpty()) {
      entity.install(structure);
      entity.setMotion(SlideMotion.resting(DoorStructureToggle.isOpen(world, structure)));
    }
  }
}
