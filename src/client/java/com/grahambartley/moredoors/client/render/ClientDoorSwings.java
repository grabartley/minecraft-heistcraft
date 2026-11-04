package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.structure.DoorSwing;
import com.grahambartley.moredoors.structure.SwingCell;
import com.grahambartley.moredoors.structure.SwingLeaf;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.math.BlockPos;

public final class ClientDoorSwings {

  public static final int HOLD_TICKS = 2;

  private final Map<BlockPos, DoorSwing> active = new ConcurrentHashMap<>();
  private final Set<BlockPos> hidden = ConcurrentHashMap.newKeySet();

  public Set<BlockPos> receive(final DoorSwing swing) {
    final Set<BlockPos> changed = new HashSet<>();
    final DoorSwing running = active.get(swing.key());
    final DoorSwing next = running == null ? swing : continued(running, swing);
    if (running != null) {
      changed.addAll(livePositions(running));
      hidden.removeAll(livePositions(running));
    }
    active.put(swing.key(), next);
    hidden.addAll(livePositions(next));
    changed.addAll(livePositions(next));
    return changed;
  }

  public Set<BlockPos> tick(final double now) {
    final Set<BlockPos> shown = new HashSet<>();
    for (final DoorSwing swing : List.copyOf(active.values())) {
      final double age = now - swing.startTick();
      if (age >= swing.ticks()) {
        final List<BlockPos> live = livePositions(swing);
        if (hidden.removeAll(live)) {
          shown.addAll(live);
        }
      }
      if (age >= swing.ticks() + HOLD_TICKS) {
        active.remove(swing.key(), swing);
      }
    }
    return shown;
  }

  public boolean hides(final BlockPos pos) {
    return hidden.contains(pos);
  }

  public Collection<DoorSwing> drawable() {
    return List.copyOf(active.values());
  }

  public Optional<SwingPose> poseAt(final BlockPos livePos, final double now) {
    for (final DoorSwing swing : active.values()) {
      for (final SwingLeaf leaf : swing.leaves()) {
        for (final SwingCell cell : leaf.cells()) {
          if (cell.livePos().equals(livePos)) {
            return Optional.of(SwingPose.of(swing, leaf, cell, now));
          }
        }
      }
    }
    return Optional.empty();
  }

  public void clear() {
    active.clear();
    hidden.clear();
  }

  static float degreesAt(final DoorSwing swing, final SwingLeaf leaf, final double now) {
    return leaf.degreesAt(LeafEasing.smooth(leaf.progressAt(now - swing.startTick())));
  }

  private static DoorSwing continued(final DoorSwing running, final DoorSwing next) {
    final List<SwingLeaf> leaves = new ArrayList<>(next.leaves().size());
    for (final SwingLeaf leaf : next.leaves()) {
      leaves.add(
          running.leaves().stream()
              .filter(leaf::turnsAbout)
              .findFirst()
              .map(old -> leaf.from(degreesAt(running, old, next.startTick())))
              .orElse(leaf));
    }
    return new DoorSwing(next.key(), next.startTick(), leaves);
  }

  private static List<BlockPos> livePositions(final DoorSwing swing) {
    return swing.leaves().stream()
        .flatMap(leaf -> leaf.cells().stream())
        .map(SwingCell::livePos)
        .toList();
  }
}
