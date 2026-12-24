package com.grahambartley.heistcraft.vault.world;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

final class RoomFill {

  private RoomFill() {}

  interface Cells {

    boolean holds(BlockPos pos);

    boolean isBarrier(BlockPos pos);

    boolean hasWallOn(BlockPos pos, Direction side);
  }

  static Optional<Set<BlockPos>> from(final Cells cells, final BlockPos start) {
    if (!cells.holds(start) || cells.isBarrier(start)) {
      return Optional.empty();
    }
    final Set<BlockPos> space = new HashSet<>(Set.of(start.toImmutable()));
    final Deque<BlockPos> reached = new ArrayDeque<>(space);
    while (!reached.isEmpty()) {
      final BlockPos from = reached.remove();
      for (final Direction way : Direction.values()) {
        final BlockPos next = from.offset(way);
        if (space.contains(next) || cells.hasWallOn(from, way)) {
          continue;
        }
        if (!cells.holds(next)) {
          return Optional.empty();
        }
        if (!cells.isBarrier(next) && !cells.hasWallOn(next, way.getOpposite())) {
          space.add(next);
          reached.add(next);
        }
      }
    }
    return Optional.of(space);
  }
}
