package com.grahambartley.heistcraft.vault.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class VaultStepPlan {

  public static final int LENGTH = 24;
  public static final int HEADROOM = 3;
  private static final int DEEPEST_FILL = 64;

  public enum Cell {
    OPEN,
    SOLID,
    FLUID
  }

  public interface Terrain {

    Cell cell(int x, int y, int z);

    int surface(int x, int z);
  }

  public record Step(BlockPos tread, Direction facing, int ground) {}

  private VaultStepPlan() {}

  public static Optional<List<Step>> plan(
      final VaultThreshold door,
      final boolean toSurface,
      final BlockBox own,
      final List<BlockBox> others,
      final Terrain terrain,
      final int bottomY) {
    final List<Step> steps = new ArrayList<>();
    final BlockPos floor = door.floor();
    final Direction side = door.out().rotateYClockwise();
    int feet = floor.getY() + 1;
    int first = 1;
    while (own.contains(floor.offset(door.out(), first))) {
      first++;
    }
    for (int away = first; away < first + LENGTH; away++) {
      final BlockPos centre = floor.offset(door.out(), away);
      if (inTheWay(others, centre, away)) {
        return Optional.of(steps);
      }
      final int stand = standAt(terrain, centre, feet, bottomY);
      if (stand == feet) {
        return toSurface && feet < terrain.surface(centre.getX(), centre.getZ())
            ? Optional.empty()
            : Optional.of(steps);
      }
      if (stand == Integer.MIN_VALUE) {
        return Optional.empty();
      }
      final boolean up = stand > feet;
      final int tread = up ? feet : feet - 1;
      for (int across = -1; across <= 1; across++) {
        final BlockPos at = centre.offset(side, across).withY(tread);
        if (across == 0 || !inTheWay(others, at, away)) {
          final int ground = up ? tread - 1 : groundUnder(terrain, at, bottomY);
          steps.add(new Step(at, up ? door.out() : door.out().getOpposite(), ground));
        }
      }
      feet = up ? feet + 1 : feet - 1;
    }
    return Optional.empty();
  }

  private static int standAt(
      final Terrain terrain, final BlockPos column, final int feet, final int bottomY) {
    if (terrain.cell(column.getX(), feet, column.getZ()) == Cell.SOLID) {
      int top = feet;
      while (top < feet + LENGTH
          && terrain.cell(column.getX(), top + 1, column.getZ()) == Cell.SOLID) {
        top++;
      }
      return top + 1;
    }
    final int lowest = Math.max(bottomY, feet - DEEPEST_FILL);
    for (int y = feet - 1; y > lowest; y--) {
      final Cell cell = terrain.cell(column.getX(), y, column.getZ());
      if (cell == Cell.FLUID) {
        return Integer.MIN_VALUE;
      }
      if (cell == Cell.SOLID) {
        return y + 1;
      }
    }
    return Integer.MIN_VALUE;
  }

  private static int groundUnder(final Terrain terrain, final BlockPos at, final int bottomY) {
    final int lowest = Math.max(bottomY, at.getY() - DEEPEST_FILL);
    int y = at.getY() - 1;
    while (y > lowest && terrain.cell(at.getX(), y, at.getZ()) != Cell.SOLID) {
      y--;
    }
    return y;
  }

  private static boolean inTheWay(final List<BlockBox> others, final BlockPos at, final int away) {
    return others.stream().anyMatch(box -> standsInTheWay(box, at, away));
  }

  static boolean standsInTheWay(final BlockBox piece, final BlockPos at, final int away) {
    return piece.contains(at.withY(piece.getMinY()))
        && piece.getMinY() <= at.getY() + away + 1 + HEADROOM
        && piece.getMaxY() >= at.getY() - away;
  }
}
