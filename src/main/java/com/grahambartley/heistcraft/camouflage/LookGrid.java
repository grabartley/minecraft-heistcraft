package com.grahambartley.heistcraft.camouflage;

import java.util.ArrayList;
import java.util.List;

public record LookGrid<T>(int width, int height, List<T> cells) {

  public LookGrid {
    if (width < 1 || height < 1) {
      throw new IllegalArgumentException("A grid of looks must be at least one by one");
    }
    if (cells == null || cells.size() != width * height) {
      throw new IllegalArgumentException("A grid of looks needs one look per cell");
    }
    cells = List.copyOf(cells);
  }

  public T at(final int column, final int row) {
    return cells.get(indexOf(column, row));
  }

  public LookGrid<T> with(final int column, final int row, final T look) {
    final List<T> changed = new ArrayList<>(cells);
    changed.set(indexOf(column, row), look);
    return new LookGrid<>(width, height, changed);
  }

  private int indexOf(final int column, final int row) {
    if (column < 0 || column >= width || row < 0 || row >= height) {
      throw new IllegalArgumentException(
          "Cell " + column + "," + row + " is not in a grid " + width + " by " + height);
    }
    return column * height + row;
  }
}
