package com.grahambartley.heistcraft.gametest.audit;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.CancellationException;
import java.util.function.LongPredicate;

public final class Walker {

  private static final int UNIT = BlockShape.UNIT;
  private static final int STEP = 4;
  private static final int CLIMB = 4;
  private static final int[][] WAYS = {{STEP, 0}, {-STEP, 0}, {0, STEP}, {0, -STEP}};
  private static final int[][] SPOTS = {{8, 8}, {5, 8}, {11, 8}, {8, 5}, {8, 11}};
  private static final int BITS = 21;
  private static final int MASK = (1 << BITS) - 1;
  private static final int MIDDLE = 1 << (BITS - 1);
  private static final double GRAZE = 1.0e-6;
  private static final int NOTHING = Integer.MIN_VALUE;

  private final AuditGrid grid;
  private final double half;
  private final double tall;
  private final int rise;
  private final int drop;
  private final boolean climbs;

  public Walker(final AuditGrid grid, final Body body, final Stride stride) {
    this.grid = grid;
    half = body.width() * UNIT / 2.0;
    tall = body.height() * UNIT;
    rise = (int) Math.round(stride.rise() * UNIT);
    drop = (int) Math.round(stride.drop() * UNIT);
    climbs = stride.climbs();
  }

  private static long node(final int x, final int z, final int feet) {
    return ((long) (x + MIDDLE) << (2 * BITS))
        | ((long) (feet + MIDDLE) << BITS)
        | (long) (z + MIDDLE);
  }

  private static int nodeX(final long node) {
    return (int) (node >>> (2 * BITS)) - MIDDLE;
  }

  private static int nodeFeet(final long node) {
    return (int) ((node >>> BITS) & MASK) - MIDDLE;
  }

  private static int nodeZ(final long node) {
    return (int) (node & MASK) - MIDDLE;
  }

  public WalkMap from(final int x, final int y, final int z) {
    return from(List.of(new int[] {x, y, z}));
  }

  public WalkMap from(final List<int[]> cells) {
    return walk(standings(cells), node -> false);
  }

  WalkMap untilReached(final List<int[]> cells, final List<Near> goals) {
    final List<Near> left = new ArrayList<>(goals);
    final LongOpenHashSet checked = new LongOpenHashSet();
    final WalkMap map =
        walk(
            standings(cells),
            node -> {
              final long cell = cellOf(node);
              if (checked.add(cell)) {
                left.removeIf(goal -> goal.holds(cell));
              }
              return left.isEmpty();
            });
    map.keepOnlyCells();
    return map;
  }

  private List<Long> standings(final List<int[]> cells) {
    final List<Long> starts = new ArrayList<>();
    for (final int[] cell : cells) {
      standing(cell[0], cell[1], cell[2]).ifPresent(starts::add);
    }
    return starts;
  }

  public WalkMap pocketFrom(final long start, final LongOpenHashSet known) {
    final WalkMap map = new WalkMap();
    final LongOpenHashSet seen = map.nodes();
    final LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
    seen.add(start);
    queue.enqueue(start);
    while (!queue.isEmpty()) {
      final long node = queue.dequeueLong();
      if (known.contains(node)) {
        map.leaked();
      } else {
        expand(node, seen, queue, map);
      }
    }
    map.forgetSettled();
    return map;
  }

  private WalkMap walk(final List<Long> starts, final LongPredicate done) {
    final WalkMap map = new WalkMap();
    final LongOpenHashSet seen = map.nodes();
    final LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
    for (final long start : starts) {
      if (seen.add(start)) {
        queue.enqueue(start);
      }
    }
    while (!queue.isEmpty()) {
      final long node = queue.dequeueLong();
      expand(node, seen, queue, map);
      if (done.test(node)) {
        break;
      }
    }
    map.forgetSettled();
    return map;
  }

  public boolean sameSpace(final int[] one, final int[] two) {
    return reachesAny(one, List.of(two)) && reachesAny(two, List.of(one));
  }

  public boolean reachesAny(final int[] start, final List<int[]> goals) {
    final Optional<Long> first = standing(start[0], start[1], start[2]);
    if (first.isEmpty()) {
      return false;
    }
    final WalkMap map = new WalkMap();
    final LongOpenHashSet wanted = new LongOpenHashSet();
    goals.forEach(goal -> wanted.add(WalkMap.key(goal[0], goal[1], goal[2])));
    final LongOpenHashSet seen = map.nodes();
    final LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
    seen.add(first.get().longValue());
    queue.enqueue(first.get());
    while (!queue.isEmpty()) {
      final long node = queue.dequeueLong();
      if (wanted.contains(cellOf(node))) {
        return true;
      }
      expand(node, seen, queue, map);
    }
    return false;
  }

  private static long cellOf(final long node) {
    return WalkMap.key(
        Math.floorDiv(nodeX(node), UNIT),
        Math.floorDiv(nodeFeet(node), UNIT),
        Math.floorDiv(nodeZ(node), UNIT));
  }

  public boolean canStandAt(final int x, final int y, final int z) {
    return standing(x, y, z).isPresent();
  }

  public boolean standsIn(final int x, final int y, final int z) {
    return standing(x, y, z).filter(node -> cellOf(node) == WalkMap.key(x, y, z)).isPresent();
  }

  public Optional<Long> standing(final int x, final int y, final int z) {
    for (final int[] spot : SPOTS) {
      final int px = x * UNIT + spot[0];
      final int pz = z * UNIT + spot[1];
      final OptionalInt feet = landing(px, pz, (y + 1) * UNIT, UNIT + UNIT);
      if (feet.isPresent() && !collides(px, pz, feet.getAsInt())) {
        return Optional.of(node(px, pz, feet.getAsInt()));
      }
      if (held(px, pz, y * UNIT) && !collides(px, pz, y * UNIT)) {
        return Optional.of(node(px, pz, y * UNIT));
      }
    }
    return Optional.empty();
  }

  private void expand(
      final long from,
      final LongOpenHashSet seen,
      final LongArrayFIFOQueue queue,
      final WalkMap map) {
    if (Thread.currentThread().isInterrupted()) {
      throw new CancellationException("The walk was stopped");
    }
    final int x = nodeX(from);
    final int z = nodeZ(from);
    final int feet = nodeFeet(from);
    map.stoodIn(Math.floorDiv(x, UNIT), Math.floorDiv(feet, UNIT), Math.floorDiv(z, UNIT));
    if (held(x, z, feet)) {
      for (final int climb : new int[] {CLIMB, -CLIMB}) {
        if (!collides(x, z, feet + climb)) {
          visit(node(x, z, feet + climb), seen, queue);
        }
      }
    }
    for (final int[] way : WAYS) {
      final int nx = x + way[0];
      final int nz = z + way[1];
      if (!insideGrid(nx, nz)) {
        continue;
      }
      final long ahead = node(nx, nz, feet);
      if (map.settled(ahead)) {
        continue;
      }
      if (collides(nx, nz, feet)) {
        final OptionalInt top = stepUp(x, z, nx, nz, feet);
        if (top.isPresent()) {
          visit(node(nx, nz, top.getAsInt()), seen, queue);
        }
        continue;
      }
      map.settle(ahead);
      if (held(nx, nz, feet)) {
        visit(ahead, seen, queue);
      } else {
        final OptionalInt land = landing(nx, nz, feet, drop);
        if (land.isPresent()) {
          visit(node(nx, nz, land.getAsInt()), seen, queue);
        }
      }
    }
  }

  private static void visit(
      final long node, final LongOpenHashSet seen, final LongArrayFIFOQueue queue) {
    if (seen.add(node)) {
      queue.enqueue(node);
    }
  }

  private boolean insideGrid(final int x, final int z) {
    return x >= grid.minX() * UNIT
        && z >= grid.minZ() * UNIT
        && x < (grid.maxX() + 1) * UNIT
        && z < (grid.maxZ() + 1) * UNIT;
  }

  private boolean held(final int x, final int z, final int feet) {
    final int cx = Math.floorDiv(x, UNIT);
    final int cz = Math.floorDiv(z, UNIT);
    final int cy = Math.floorDiv(feet, UNIT);
    final AuditCell cell = grid.at(cx, cy, cz);
    return (cell.climbable() && climbs) || cell.water();
  }

  private int firstCell(final double edge) {
    return (int) Math.floor((edge + GRAZE) / UNIT);
  }

  private int lastCell(final double edge) {
    return (int) Math.floor((edge - GRAZE) / UNIT);
  }

  boolean collides(final int x, final int z, final int feet) {
    final double minX = x - half;
    final double maxX = x + half;
    final double minZ = z - half;
    final double maxZ = z + half;
    final double top = feet + tall;
    for (int cx = firstCell(minX); cx <= lastCell(maxX); cx++) {
      for (int cz = firstCell(minZ); cz <= lastCell(maxZ); cz++) {
        for (int cy = firstCell(feet); cy <= lastCell(top); cy++) {
          final AuditCell cell = grid.at(cx, cy, cz);
          if (cell.hazard()) {
            return true;
          }
          if (cell.hasBody()
              && overlaps(cell.shape(), cx, cy, cz, minX, maxX, minZ, maxZ, feet, top)) {
            return true;
          }
        }
      }
    }
    return false;
  }

  private static boolean overlaps(
      final BlockShape shape,
      final int cx,
      final int cy,
      final int cz,
      final double minX,
      final double maxX,
      final double minZ,
      final double maxZ,
      final double minY,
      final double maxY) {
    for (int box = 0; box < shape.boxes(); box++) {
      if (cx * UNIT + shape.minX(box) < maxX - GRAZE
          && cx * UNIT + shape.maxX(box) > minX + GRAZE
          && cz * UNIT + shape.minZ(box) < maxZ - GRAZE
          && cz * UNIT + shape.maxZ(box) > minZ + GRAZE
          && cy * UNIT + shape.minY(box) < maxY - GRAZE
          && cy * UNIT + shape.maxY(box) > minY + GRAZE) {
        return true;
      }
    }
    return false;
  }

  private OptionalInt landing(final int x, final int z, final int feet, final int reach) {
    for (int cy = Math.floorDiv(feet, UNIT); (cy + 1) * UNIT >= feet - reach; cy--) {
      final int top = highestTop(x, z, cy, feet);
      if (held(x, z, cy * UNIT)) {
        return OptionalInt.of(Math.max(top, Math.min(feet, (cy + 1) * UNIT - CLIMB)));
      }
      if (top != NOTHING) {
        return top >= feet - reach ? OptionalInt.of(top) : OptionalInt.empty();
      }
      if (burnsAt(x, z, cy)) {
        return OptionalInt.empty();
      }
    }
    return OptionalInt.empty();
  }

  private boolean burnsAt(final int x, final int z, final int cy) {
    for (int cx = firstCell(x - half); cx <= lastCell(x + half); cx++) {
      for (int cz = firstCell(z - half); cz <= lastCell(z + half); cz++) {
        if (grid.at(cx, cy, cz).hazard()) {
          return true;
        }
      }
    }
    return false;
  }

  private int highestTop(final int x, final int z, final int cy, final int feet) {
    int best = NOTHING;
    for (int cx = firstCell(x - half); cx <= lastCell(x + half); cx++) {
      for (int cz = firstCell(z - half); cz <= lastCell(z + half); cz++) {
        final BlockShape shape = grid.at(cx, cy, cz).shape();
        for (int box = 0; box < shape.boxes(); box++) {
          final int top = cy * UNIT + (int) shape.maxY(box);
          if (top <= feet
              && top > best
              && cx * UNIT + shape.minX(box) < x + half - GRAZE
              && cx * UNIT + shape.maxX(box) > x - half + GRAZE
              && cz * UNIT + shape.minZ(box) < z + half - GRAZE
              && cz * UNIT + shape.maxZ(box) > z - half + GRAZE) {
            best = top;
          }
        }
      }
    }
    return best;
  }

  private OptionalInt stepUp(
      final int fromX, final int fromZ, final int x, final int z, final int feet) {
    final double minX = x - half;
    final double maxX = x + half;
    final double minZ = z - half;
    final double maxZ = z + half;
    int best = Integer.MAX_VALUE;
    final int limit = feet + rise;
    for (int cy = firstCell(feet); cy <= lastCell(limit + 1.0); cy++) {
      for (int cx = firstCell(minX); cx <= lastCell(maxX); cx++) {
        for (int cz = firstCell(minZ); cz <= lastCell(maxZ); cz++) {
          final BlockShape shape = grid.at(cx, cy, cz).shape();
          for (int box = 0; box < shape.boxes(); box++) {
            final int top = cy * UNIT + (int) shape.maxY(box);
            if (top > feet
                && top <= limit
                && top < best
                && !collides(fromX, fromZ, top)
                && !collides(x, z, top)) {
              best = top;
            }
          }
        }
      }
    }
    return best == Integer.MAX_VALUE ? OptionalInt.empty() : OptionalInt.of(best);
  }
}
