package com.grahambartley.heistcraft.block;

import net.minecraft.util.StringIdentifiable;

public enum DoorColumn implements StringIdentifiable {
  ONLY("only"),
  FIRST("first"),
  INNER("inner"),
  LAST("last");

  private final String name;

  DoorColumn(final String name) {
    this.name = name;
  }

  public static DoorColumn forColumn(final int column, final int leafWidth) {
    if (leafWidth == 1) {
      return ONLY;
    }
    if (column == 0) {
      return FIRST;
    }
    return column == leafWidth - 1 ? LAST : INNER;
  }

  @Override
  public String asString() {
    return name;
  }
}
