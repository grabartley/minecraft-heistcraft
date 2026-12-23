package com.grahambartley.heistcraft.vault.world;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

final class WayOutWalk {

  static final int MOST_CELLS = 60000;
  static final int DEEPEST_DROP = 3;

  private final Terrain terrain;

  WayOutWalk(final Terrain terrain) {
    this.terrain = terrain;
  }

  interface Terrain {

    boolean clear(BlockPos pos);

    boolean holdsUp(BlockPos pos);

    boolean climbable(BlockPos pos);
  }

  Optional<BlockPos> nearest(final BlockPos from, final Predicate<BlockPos> wanted) {
    final Deque<BlockPos> waiting = new ArrayDeque<>(List.of(from));
    final Set<BlockPos> seen = new HashSet<>(waiting);
    while (!waiting.isEmpty() && seen.size() < MOST_CELLS) {
      final BlockPos at = waiting.removeFirst();
      if (standsAt(at) && wanted.test(at)) {
        return Optional.of(at);
      }
      stepsFrom(at).stream().filter(seen::add).forEach(waiting::addLast);
    }
    return Optional.empty();
  }

  private List<BlockPos> stepsFrom(final BlockPos at) {
    final List<BlockPos> steps = new ArrayList<>();
    if (terrain.climbable(at) && fits(at.up())) {
      steps.add(at.up());
    }
    if (terrain.climbable(at.down()) || !standsAt(at)) {
      drop(at).ifPresent(steps::add);
    }
    for (final Direction side : Direction.Type.HORIZONTAL) {
      final BlockPos beside = at.offset(side);
      if (fits(beside)) {
        drop(beside.up()).ifPresent(steps::add);
      } else if (terrain.clear(at.up(2)) && fits(beside.up()) && standsAt(beside.up())) {
        steps.add(beside.up());
      }
    }
    return steps;
  }

  private Optional<BlockPos> drop(final BlockPos above) {
    BlockPos feet = above.down();
    for (int fallen = 0; fallen <= DEEPEST_DROP && terrain.clear(feet); fallen++) {
      if (standsAt(feet) || terrain.climbable(feet)) {
        return Optional.of(feet);
      }
      feet = feet.down();
    }
    return Optional.empty();
  }

  private boolean standsAt(final BlockPos feet) {
    return fits(feet) && terrain.holdsUp(feet.down());
  }

  private boolean fits(final BlockPos feet) {
    return terrain.clear(feet) && terrain.clear(feet.up());
  }
}
