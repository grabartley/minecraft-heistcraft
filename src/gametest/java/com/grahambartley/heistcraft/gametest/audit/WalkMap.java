package com.grahambartley.heistcraft.gametest.audit;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

public final class WalkMap {

  private static final int BITS = 21;
  private static final int MASK = (1 << BITS) - 1;
  private static final int MIDDLE = 1 << (BITS - 1);

  private final LongSet stood = new LongOpenHashSet();
  private final LongOpenHashSet nodes = new LongOpenHashSet();
  private final LongOpenHashSet settled = new LongOpenHashSet();

  private boolean leaks;

  LongOpenHashSet nodes() {
    return nodes;
  }

  boolean settled(final long node) {
    return settled.contains(node);
  }

  void settle(final long node) {
    settled.add(node);
  }

  void forgetSettled() {
    settled.clear();
    settled.trim();
  }

  void keepOnlyCells() {
    forgetSettled();
    nodes.clear();
    nodes.trim();
  }

  void leaked() {
    leaks = true;
  }

  public boolean leaks() {
    return leaks;
  }

  static long key(final int x, final int y, final int z) {
    return ((long) (x + MIDDLE) << (2 * BITS))
        | ((long) (y + MIDDLE) << BITS)
        | (long) (z + MIDDLE);
  }

  static int keyX(final long key) {
    return (int) (key >>> (2 * BITS)) - MIDDLE;
  }

  static int keyY(final long key) {
    return (int) ((key >>> BITS) & MASK) - MIDDLE;
  }

  static int keyZ(final long key) {
    return (int) (key & MASK) - MIDDLE;
  }

  void stoodIn(final int x, final int y, final int z) {
    stood.add(key(x, y, z));
  }

  public boolean isEmpty() {
    return stood.isEmpty();
  }

  public int cells() {
    return stood.size();
  }

  public boolean stoodIn(final long cell) {
    return stood.contains(cell);
  }

  public boolean reaches(final int x, final int y, final int z) {
    return stood.contains(key(x, y, z));
  }

  public boolean reachesNear(
      final int x, final int y, final int z, final int across, final int below, final int above) {
    for (int dx = -across; dx <= across; dx++) {
      for (int dz = -across; dz <= across; dz++) {
        for (int dy = -below; dy <= above; dy++) {
          if (stood.contains(key(x + dx, y + dy, z + dz))) {
            return true;
          }
        }
      }
    }
    return false;
  }

  public LongSet cellsStood() {
    return stood;
  }
}
