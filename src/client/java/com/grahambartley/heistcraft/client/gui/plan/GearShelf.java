package com.grahambartley.heistcraft.client.gui.plan;

final class GearShelf {

  static final int IN_ROW = 16;
  static final int ROWS = 2;

  private final int items;
  private int firstRow;

  GearShelf(final int items) {
    this.items = items;
  }

  boolean overflows() {
    return lastFirstRow() > 0;
  }

  boolean scroll(final int rows) {
    final int before = firstRow;
    firstRow = Math.clamp(firstRow + rows, 0, lastFirstRow());
    return firstRow != before;
  }

  boolean shows(final int index) {
    return rowOf(index) >= 0 && rowOf(index) < ROWS;
  }

  int rowOf(final int index) {
    return index / IN_ROW - firstRow;
  }

  int columnOf(final int index) {
    return index % IN_ROW;
  }

  int position() {
    return firstRow + 1;
  }

  int positions() {
    return lastFirstRow() + 1;
  }

  private int lastFirstRow() {
    return Math.max(0, Math.ceilDiv(items, IN_ROW) - ROWS);
  }
}
