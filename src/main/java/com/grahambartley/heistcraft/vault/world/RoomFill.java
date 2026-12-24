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

    boolean isDoorway(BlockPos pos);

    boolean isScreen(BlockPos pos);

    boolean hasWallOn(BlockPos pos, Direction side);
  }

  static Optional<Set<BlockPos>> from(final Cells cells, final BlockPos start) {
    if (!cells.holds(start) || stops(cells, start)) {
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
        if (!stops(cells, next) && !cells.hasWallOn(next, way.getOpposite())) {
          space.add(next);
          reached.add(next);
        }
      }
    }
    return Optional.of(withItsOwnScreens(cells, space));
  }

  private static boolean stops(final Cells cells, final BlockPos pos) {
    return cells.isDoorway(pos) || cells.isScreen(pos);
  }

  private static Set<BlockPos> withItsOwnScreens(final Cells cells, final Set<BlockPos> space) {
    final Set<BlockPos> room = new HashSet<>(space);
    final Set<BlockPos> checked = new HashSet<>();
    for (final BlockPos from : space) {
      for (final Direction way : Direction.values()) {
        final BlockPos next = from.offset(way);
        if (isScreen(cells, next) && !checked.contains(next)) {
          final Set<BlockPos> screen = screenAt(cells, next);
          checked.addAll(screen);
          if (screen.stream().allMatch(part -> facesOnly(cells, space, part))) {
            room.addAll(screen);
          }
        }
      }
    }
    return room;
  }

  private static Set<BlockPos> screenAt(final Cells cells, final BlockPos start) {
    final Set<BlockPos> screen = new HashSet<>(Set.of(start));
    final Deque<BlockPos> reached = new ArrayDeque<>(screen);
    while (!reached.isEmpty()) {
      final BlockPos from = reached.remove();
      for (final Direction way : Direction.values()) {
        final BlockPos next = from.offset(way);
        if (isScreen(cells, next) && screen.add(next)) {
          reached.add(next);
        }
      }
    }
    return screen;
  }

  private static boolean isScreen(final Cells cells, final BlockPos pos) {
    return cells.holds(pos) && cells.isScreen(pos) && !cells.isDoorway(pos);
  }

  private static boolean facesOnly(
      final Cells cells, final Set<BlockPos> space, final BlockPos part) {
    for (final Direction way : Direction.values()) {
      final BlockPos next = part.offset(way);
      final boolean opensElsewhere =
          !cells.holds(next)
              || (!space.contains(next)
                  && !stops(cells, next)
                  && !cells.hasWallOn(next, way.getOpposite()));
      if (opensElsewhere) {
        return false;
      }
    }
    return true;
  }
}
