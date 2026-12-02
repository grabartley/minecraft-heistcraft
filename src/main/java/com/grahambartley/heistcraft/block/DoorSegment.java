package com.grahambartley.heistcraft.block;

import net.minecraft.util.StringIdentifiable;

public enum DoorSegment implements StringIdentifiable {
  BOTTOM("bottom"),
  MIDDLE("middle"),
  TOP("top");

  private final String name;

  DoorSegment(final String name) {
    this.name = name;
  }

  public static DoorSegment forRow(final int row, final int height) {
    if (row == 0) {
      return BOTTOM;
    }
    return row == height - 1 ? TOP : MIDDLE;
  }

  @Override
  public String asString() {
    return name;
  }
}
