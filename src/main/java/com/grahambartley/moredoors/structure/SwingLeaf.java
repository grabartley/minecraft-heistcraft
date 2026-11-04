package com.grahambartley.moredoors.structure;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public record SwingLeaf(
    Vec3d pivot,
    Direction.Axis axis,
    float fromDegrees,
    float toDegrees,
    int ticks,
    List<SwingCell> cells) {

  public SwingLeaf {
    if (ticks < 1) {
      throw new IllegalArgumentException("A swing takes at least one tick, not " + ticks);
    }
    cells = List.copyOf(cells);
  }

  public double progressAt(final double ticksSinceStart) {
    return Math.max(0.0, Math.min(1.0, ticksSinceStart / ticks));
  }

  public float degreesAt(final double easedProgress) {
    return (float) (fromDegrees + (toDegrees - fromDegrees) * easedProgress);
  }

  public SwingLeaf from(final float degrees) {
    final float whole = Math.abs(toDegrees - fromDegrees);
    final float left = Math.abs(toDegrees - degrees);
    final int remaining = whole == 0.0f ? ticks : Math.max(1, Math.round(ticks * left / whole));
    return new SwingLeaf(pivot, axis, degrees, toDegrees, remaining, cells);
  }

  public boolean movesTheSameCellsAs(final SwingLeaf other) {
    return drawnAt().equals(other.drawnAt());
  }

  public boolean sharesACellWith(final SwingLeaf other) {
    return other.cells.stream().anyMatch(cell -> drawnAt().contains(cell.drawnAt()));
  }

  public List<BlockPos> livePositions() {
    return cells.stream().map(SwingCell::livePos).toList();
  }

  private Set<BlockPos> drawnAt() {
    return cells.stream().map(SwingCell::drawnAt).collect(Collectors.toUnmodifiableSet());
  }
}
