package com.grahambartley.heistcraft.gametest.audit;

import java.util.ArrayList;
import java.util.List;

public record SealedOpening(int x, int y, int z, String facing, int width, int height) {

  public List<int[]> closedCells() {
    final String span = Compass.turned(facing, 1);
    final List<int[]> cells = new ArrayList<>();
    for (int across = 0; across < width; across++) {
      for (int rise = 0; rise < height; rise++) {
        cells.add(
            new int[] {x + Compass.dx(span) * across, y + rise, z + Compass.dz(span) * across});
      }
    }
    return cells;
  }

  public List<int[]> swingCells() {
    final List<int[]> cells = new ArrayList<>();
    for (int out = 1; out < width; out++) {
      for (int rise = 0; rise < height; rise++) {
        cells.add(new int[] {x + Compass.dx(facing) * out, y + rise, z + Compass.dz(facing) * out});
      }
    }
    return cells;
  }
}
