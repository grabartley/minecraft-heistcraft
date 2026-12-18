package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.leaf.DutchRows;

public enum DutchDoorState {
  CLOSED,
  UPPER_OPEN,
  OPEN;

  public static DutchDoorState of(final boolean lowerOpen, final boolean upperOpen) {
    if (lowerOpen) {
      return OPEN;
    }
    return upperOpen ? UPPER_OPEN : CLOSED;
  }

  public DutchDoorState afterClicking(final boolean upperPart) {
    if (this == OPEN) {
      return CLOSED;
    }
    if (!upperPart) {
      return OPEN;
    }
    return this == CLOSED ? UPPER_OPEN : CLOSED;
  }

  public boolean opensRow(final int row, final int height) {
    return switch (this) {
      case CLOSED -> false;
      case UPPER_OPEN -> DutchRows.isUpper(row, height);
      case OPEN -> true;
    };
  }

  public boolean isMoreOpenThan(final DutchDoorState other) {
    return ordinal() > other.ordinal();
  }
}
