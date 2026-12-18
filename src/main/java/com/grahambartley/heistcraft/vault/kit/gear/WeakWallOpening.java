package com.grahambartley.heistcraft.vault.kit.gear;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class WeakWallOpening {

  public static final int MOST_BLOCKS = 32;

  private WeakWallOpening() {}

  public static Set<BlockPos> wall(final BlockPos start, final Predicate<BlockPos> weak) {
    final Set<BlockPos> wall = new LinkedHashSet<>();
    if (!weak.test(start)) {
      return wall;
    }
    final Deque<BlockPos> open = new ArrayDeque<>();
    open.add(start.toImmutable());
    wall.add(start.toImmutable());
    while (!open.isEmpty() && wall.size() < MOST_BLOCKS) {
      final BlockPos at = open.poll();
      for (final Direction side : Direction.values()) {
        final BlockPos next = at.offset(side);
        if (wall.size() < MOST_BLOCKS && !wall.contains(next) && weak.test(next)) {
          wall.add(next);
          open.add(next);
        }
      }
    }
    return wall;
  }
}
