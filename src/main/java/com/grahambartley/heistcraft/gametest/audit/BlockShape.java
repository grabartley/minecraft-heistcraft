package com.grahambartley.heistcraft.gametest.audit;

import java.util.Arrays;

public final class BlockShape {

  public static final int UNIT = 16;
  private static final int BOX = 6;
  public static final BlockShape EMPTY = new BlockShape(new double[0]);
  public static final BlockShape FULL = new BlockShape(new double[] {0, 0, 0, UNIT, UNIT, UNIT});

  private final double[] edges;

  private BlockShape(final double[] edges) {
    this.edges = edges;
  }

  public static BlockShape ofBoxes(final double... edges) {
    if (edges.length % BOX != 0) {
      throw new IllegalArgumentException("A box takes six edges");
    }
    return new BlockShape(edges.clone());
  }

  public boolean isEmpty() {
    return edges.length == 0;
  }

  public boolean isFull() {
    return Arrays.equals(edges, FULL.edges);
  }

  public int boxes() {
    return edges.length / BOX;
  }

  public double minX(final int box) {
    return edges[box * BOX];
  }

  public double minY(final int box) {
    return edges[box * BOX + 1];
  }

  public double minZ(final int box) {
    return edges[box * BOX + 2];
  }

  public double maxX(final int box) {
    return edges[box * BOX + 3];
  }

  public double maxY(final int box) {
    return edges[box * BOX + 4];
  }

  public double maxZ(final int box) {
    return edges[box * BOX + 5];
  }

  public double top() {
    double top = 0;
    for (int box = 0; box < boxes(); box++) {
      top = Math.max(top, maxY(box));
    }
    return top;
  }
}
