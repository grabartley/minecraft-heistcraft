package com.grahambartley.heistcraft.gametest;

import java.util.Map;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkStatus;

public final class StructureStarts {

  private static final int REFERENCE_REACH = 8;

  private StructureStarts() {}

  public static void put(final ServerWorld world, final StructureStart start) {
    final ChunkPos home = start.getPos();
    finishReadersOf(world, home);
    world.getChunk(home.x, home.z).setStructureStart(start.getStructure(), start);
  }

  public static void clear(final ServerWorld world, final ChunkPos home) {
    finishReadersOf(world, home);
    world.getChunk(home.x, home.z).setStructureStarts(Map.of());
  }

  private static void finishReadersOf(final ServerWorld world, final ChunkPos home) {
    ChunkPos.stream(home, REFERENCE_REACH)
        .forEach(pos -> world.getChunk(pos.x, pos.z, ChunkStatus.STRUCTURE_REFERENCES));
  }
}
