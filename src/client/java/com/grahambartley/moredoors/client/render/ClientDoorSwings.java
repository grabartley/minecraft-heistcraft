package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.structure.DoorSwing;
import com.grahambartley.moredoors.structure.SwingCell;
import com.grahambartley.moredoors.structure.SwingLeaf;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.util.math.BlockPos;

public final class ClientDoorSwings {

  public static final int HOLD_TICKS = 2;

  private final List<RunningLeaf> running = new CopyOnWriteArrayList<>();
  private final Set<BlockPos> hidden = ConcurrentHashMap.newKeySet();
  private Object world;

  public Set<BlockPos> receive(final Object in, final DoorSwing swing, final double now) {
    enter(in);
    final Set<BlockPos> touched = new HashSet<>();
    for (final SwingLeaf leaf : swing.leaves()) {
      final List<RunningLeaf> replaced =
          running.stream()
              .filter(old -> old.key().equals(swing.key()) && old.leaf().sharesACellWith(leaf))
              .toList();
      final RunningLeaf next =
          replaced.stream()
              .filter(old -> old.leaf().movesTheSameCellsAs(leaf))
              .findFirst()
              .map(old -> old.carriedOnBy(leaf, now))
              .orElseGet(() -> new RunningLeaf(swing.key(), leaf, now));
      running.add(next);
      running.removeAll(replaced);
      touched.addAll(leaf.livePositions());
      replaced.forEach(old -> touched.addAll(old.leaf().livePositions()));
    }
    hideOnlyWhatTurnsAt(now);
    return touched;
  }

  public Set<BlockPos> tick(final Object in, final double now) {
    enter(in);
    final Set<BlockPos> before = Set.copyOf(hidden);
    running.removeIf(leaf -> !leaf.isDrawnAt(now));
    hideOnlyWhatTurnsAt(now);
    final Set<BlockPos> shown = new HashSet<>(before);
    shown.removeAll(hidden);
    return shown;
  }

  public boolean hides(final BlockPos pos) {
    return hidden.contains(pos);
  }

  public List<RunningLeaf> drawable() {
    return List.copyOf(running);
  }

  public Optional<SwingPose> poseAt(final BlockPos livePos, final double now) {
    for (final RunningLeaf leaf : running) {
      for (final SwingCell cell : leaf.leaf().cells()) {
        if (cell.livePos().equals(livePos)) {
          return Optional.of(SwingPose.of(leaf, cell, now));
        }
      }
    }
    return Optional.empty();
  }

  public void clear() {
    running.clear();
    hidden.clear();
    world = null;
  }

  private void enter(final Object in) {
    if (world != in) {
      running.clear();
      hidden.clear();
      world = in;
    }
  }

  private void hideOnlyWhatTurnsAt(final double now) {
    final Set<BlockPos> turning = new HashSet<>();
    for (final RunningLeaf leaf : running) {
      if (leaf.isTurningAt(now)) {
        turning.addAll(leaf.leaf().livePositions());
      }
    }
    hidden.addAll(turning);
    hidden.retainAll(turning);
  }
}
