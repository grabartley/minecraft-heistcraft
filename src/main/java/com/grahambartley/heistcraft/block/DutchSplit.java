package com.grahambartley.heistcraft.block;

import com.grahambartley.heistcraft.structure.DutchDoorParts;
import net.minecraft.util.StringIdentifiable;

public enum DutchSplit implements StringIdentifiable {
  NONE("none"),
  BELOW("below"),
  ABOVE("above");

  private final String name;

  DutchSplit(final String name) {
    this.name = name;
  }

  public static DutchSplit forRow(final int row, final int height) {
    final int firstUpper = DutchDoorParts.firstUpperRow(height);
    if (row == firstUpper) {
      return ABOVE;
    }
    return row == firstUpper - 1 ? BELOW : NONE;
  }

  @Override
  public String asString() {
    return name;
  }
}
