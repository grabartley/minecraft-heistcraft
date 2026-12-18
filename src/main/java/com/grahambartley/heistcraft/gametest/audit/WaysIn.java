package com.grahambartley.heistcraft.gametest.audit;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

public final class WaysIn {

  private static final int HIGHEST_DOORSTEP = 6;

  private WaysIn() {}

  static List<List<int[]>> of(final AuditGrid grid, final Layout layout) {
    final List<List<int[]>> ways = new ArrayList<>();
    layout.structure().groundY().ifPresent(y -> ways.add(aroundTheEdge(grid, y + 1)));
    ways.addAll(mouths(grid, layout));
    return ways;
  }

  private static List<int[]> aroundTheEdge(final AuditGrid grid, final int y) {
    final List<int[]> ring = new ArrayList<>();
    for (int x = grid.minX(); x <= grid.maxX(); x++) {
      ring.add(new int[] {x, y, grid.minZ()});
      ring.add(new int[] {x, y, grid.maxZ()});
    }
    for (int z = grid.minZ(); z <= grid.maxZ(); z++) {
      ring.add(new int[] {grid.minX(), y, z});
      ring.add(new int[] {grid.maxX(), y, z});
    }
    return ring;
  }

  private static boolean inAnyPiece(final Layout layout, final int x, final int y, final int z) {
    return layout.pieces().stream().anyMatch(piece -> piece.contains(x, y, z));
  }

  private static List<List<int[]>> mouths(final AuditGrid grid, final Layout layout) {
    final Walker walker = new Walker(grid, Body.PLAYER, Stride.WALK);
    final Set<Long> open = new HashSet<>();
    for (final PlacedPiece piece : layout.pieces()) {
      for (int x = piece.originX(); x <= piece.maxX(); x++) {
        for (int z = piece.originZ(); z <= piece.maxZ(); z++) {
          if (!onRim(layout, x, piece.originY(), z, piece)) {
            continue;
          }
          for (int y = piece.originY(); y <= piece.maxY(); y++) {
            if (onRim(layout, x, y, z, piece)
                && isMouth(grid, walker, x, y, z)
                && !isRoofEdge(grid, layout, x, y, z)) {
              open.add(WalkMap.key(x, y, z));
            }
          }
        }
      }
    }
    return clusters(open);
  }

  private static boolean onRim(
      final Layout layout, final int x, final int y, final int z, final PlacedPiece piece) {
    return !inAnyPiece(layout, x + 1, y, z)
        || !inAnyPiece(layout, x - 1, y, z)
        || !inAnyPiece(layout, x, y, z + 1)
        || !inAnyPiece(layout, x, y, z - 1);
  }

  private static boolean isRoofEdge(
      final AuditGrid grid, final Layout layout, final int x, final int y, final int z) {
    final OptionalInt ground = layout.structure().groundY();
    if (ground.isEmpty() || y <= ground.getAsInt() + HIGHEST_DOORSTEP) {
      return false;
    }
    for (int up = y + 2; up <= grid.maxY(); up++) {
      if (grid.at(x, up, z).hasBody()) {
        return false;
      }
    }
    return true;
  }

  private static boolean isMouth(
      final AuditGrid grid, final Walker walker, final int x, final int y, final int z) {
    return !grid.at(x, y, z).hasBody()
        && !grid.isUnset(x, y, z)
        && !grid.at(x, y + 1, z).hasBody()
        && grid.at(x, y - 1, z).hasBody()
        && walker.canStandAt(x, y, z);
  }

  private static List<List<int[]>> clusters(final Set<Long> open) {
    final List<List<int[]>> found = new ArrayList<>();
    final Set<Long> left = new HashSet<>(open);
    while (!left.isEmpty()) {
      final long seed = left.iterator().next();
      left.remove(seed);
      final Deque<Long> queue = new ArrayDeque<>(List.of(seed));
      final List<int[]> cluster = new ArrayList<>();
      while (!queue.isEmpty()) {
        final long cell = queue.poll();
        final int x = WalkMap.keyX(cell);
        final int y = WalkMap.keyY(cell);
        final int z = WalkMap.keyZ(cell);
        cluster.add(new int[] {x, y, z});
        for (int dx = -1; dx <= 1; dx++) {
          for (int dy = -1; dy <= 1; dy++) {
            for (int dz = -1; dz <= 1; dz++) {
              final long near = WalkMap.key(x + dx, y + dy, z + dz);
              if (left.remove(near)) {
                queue.add(near);
              }
            }
          }
        }
      }
      found.add(cluster);
    }
    return found;
  }
}
