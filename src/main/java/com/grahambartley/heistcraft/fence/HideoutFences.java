package com.grahambartley.heistcraft.fence;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.structure.StructureType;

public final class HideoutFences {

  private static final int SECTION_SIZE = 16;
  private static final Map<RegistryKey<World>, Deque<BlockPos>> WAITING = new HashMap<>();

  private HideoutFences() {}

  public static void register() {
    ServerChunkEvents.CHUNK_LOAD.register(HideoutFences::chunkLoaded);
    ServerTickEvents.END_WORLD_TICK.register(HideoutFences::settleWaiting);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> WAITING.clear());
  }

  public static boolean settle(final ServerWorld world, final BlockPos ledger) {
    if (!Hideouts.enabled() || !HideoutFenceLog.of(world).claim(ledger.asLong())) {
      return false;
    }
    Fences.spawnAt(world, standingBeside(world, ledger));
    return true;
  }

  private static BlockPos standingBeside(final ServerWorld world, final BlockPos ledger) {
    for (final Direction side : Direction.Type.HORIZONTAL) {
      final BlockPos feet = ledger.offset(side);
      if (world.getBlockState(feet).isReplaceable()
          && world.getBlockState(feet.up()).isReplaceable()) {
        return feet;
      }
    }
    return ledger.up();
  }

  private static void chunkLoaded(final ServerWorld world, final WorldChunk chunk) {
    final boolean jigsaw =
        chunk.getStructureReferences().keySet().stream()
            .anyMatch(structure -> structure.getType() == StructureType.JIGSAW);
    if (!jigsaw) {
      return;
    }
    final ChunkSection[] sections = chunk.getSectionArray();
    for (int index = 0; index < sections.length; index++) {
      final ChunkSection section = sections[index];
      if (!section.isEmpty() && section.hasAny(HideoutFences::isLedger)) {
        queueLedgers(world, chunk, section, index);
      }
    }
  }

  private static void queueLedgers(
      final ServerWorld world,
      final WorldChunk chunk,
      final ChunkSection section,
      final int index) {
    final ChunkPos pos = chunk.getPos();
    final int baseY = ChunkSectionPos.getBlockCoord(chunk.sectionIndexToCoord(index));
    for (int y = 0; y < SECTION_SIZE; y++) {
      for (int z = 0; z < SECTION_SIZE; z++) {
        for (int x = 0; x < SECTION_SIZE; x++) {
          if (isLedger(section.getBlockState(x, y, z))) {
            WAITING
                .computeIfAbsent(world.getRegistryKey(), key -> new ArrayDeque<>())
                .add(new BlockPos(pos.getStartX() + x, baseY + y, pos.getStartZ() + z));
          }
        }
      }
    }
  }

  private static boolean isLedger(final BlockState state) {
    return state.isOf(Fences.ledger());
  }

  private static void settleWaiting(final ServerWorld world) {
    final Deque<BlockPos> waiting = WAITING.get(world.getRegistryKey());
    while (waiting != null && !waiting.isEmpty()) {
      final BlockPos ledger = waiting.poll();
      if (inAHideout(world, ledger)) {
        settle(world, ledger);
      }
    }
  }

  private static boolean inAHideout(final ServerWorld world, final BlockPos ledger) {
    return world
        .getStructureAccessor()
        .getStructureStarts(new ChunkPos(ledger), structure -> true)
        .stream()
        .flatMap(start -> start.getChildren().stream())
        .anyMatch(
            piece -> Hideouts.isHideoutPiece(piece) && piece.getBoundingBox().contains(ledger));
  }
}
