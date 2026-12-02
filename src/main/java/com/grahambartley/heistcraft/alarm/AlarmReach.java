package com.grahambartley.heistcraft.alarm;

import com.grahambartley.heistcraft.keyhole.KeyholeSwitchBlockEntity;
import com.grahambartley.heistcraft.knock.Doorbells;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class AlarmReach {

  private static final int SECTION_MASK = 15;

  private AlarmReach() {}

  public static List<BlockPos> keyholesNear(
      final ServerWorld world, final BlockPos centre, final UUID lockId, final int radius) {
    final List<BlockPos> found = new ArrayList<>();
    forEachLoadedChunk(
        world,
        centre,
        radius,
        chunk -> {
          for (final BlockEntity entity : chunk.getBlockEntities().values()) {
            if (entity instanceof KeyholeSwitchBlockEntity keyhole
                && keyhole.lockId().filter(lockId::equals).isPresent()
                && isWithin(centre, entity.getPos(), radius)) {
              found.add(entity.getPos());
            }
          }
        });
    return found;
  }

  public static List<BlockPos> doorbellsNear(
      final ServerWorld world, final BlockPos centre, final int radius) {
    final List<BlockPos> found = new ArrayList<>();
    if (radius == 0) {
      return found;
    }
    forEachLoadedChunk(
        world,
        centre,
        radius,
        chunk -> {
          for (int index = 0; index < chunk.getSectionArray().length; index++) {
            final ChunkSection section = chunk.getSection(index);
            if (!section.isEmpty() && section.hasAny(AlarmReach::isDoorbell)) {
              collect(chunk, index, section, centre, radius, found);
            }
          }
        });
    return found;
  }

  private static void collect(
      final WorldChunk chunk,
      final int index,
      final ChunkSection section,
      final BlockPos centre,
      final int radius,
      final List<BlockPos> found) {
    final ChunkPos chunkPos = chunk.getPos();
    final int bottom = ChunkSectionPos.getBlockCoord(chunk.sectionIndexToCoord(index));
    for (int x = 0; x <= SECTION_MASK; x++) {
      for (int y = 0; y <= SECTION_MASK; y++) {
        for (int z = 0; z <= SECTION_MASK; z++) {
          final BlockPos pos =
              new BlockPos(chunkPos.getStartX() + x, bottom + y, chunkPos.getStartZ() + z);
          if (isDoorbell(section.getBlockState(x, y, z)) && isWithin(centre, pos, radius)) {
            found.add(pos);
          }
        }
      }
    }
  }

  private static boolean isDoorbell(final BlockState state) {
    return state.isOf(Doorbells.block());
  }

  private static void forEachLoadedChunk(
      final ServerWorld world,
      final BlockPos centre,
      final int radius,
      final Consumer<WorldChunk> visit) {
    final int reach = ChunkSectionPos.getSectionCoord(radius) + 1;
    final int middleX = ChunkSectionPos.getSectionCoord(centre.getX());
    final int middleZ = ChunkSectionPos.getSectionCoord(centre.getZ());
    for (int x = middleX - reach; x <= middleX + reach; x++) {
      for (int z = middleZ - reach; z <= middleZ + reach; z++) {
        final WorldChunk chunk = world.getChunkManager().getWorldChunk(x, z);
        if (chunk != null) {
          visit.accept(chunk);
        }
      }
    }
  }

  private static boolean isWithin(final BlockPos centre, final BlockPos pos, final int radius) {
    return centre.getSquaredDistance(pos) <= (double) radius * radius;
  }
}
