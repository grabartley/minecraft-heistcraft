package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.doormodel.families.DutchDoor;
import com.grahambartley.heistcraft.tools.doormodel.families.PetDoor;
import java.util.Map;

@FunctionalInterface
public interface CellState {

  CellState NONE = (want, row, column, width, height) -> {};

  void add(Map<String, String> want, int row, int column, int width, int height);

  static CellState forStyle(final String style, final String flap) {
    return switch (style) {
      case DutchDoor.STYLE -> dutchSplit();
      case PetDoor.STYLE -> petFlap(flap);
      default -> NONE;
    };
  }

  static CellState dutchSplit() {
    return (want, row, column, width, height) -> {
      final int upper = Opening.upperFrom(height);
      want.put("split", row == upper ? "above" : row == upper - 1 ? "below" : "none");
    };
  }

  static CellState petFlap(final String flap) {
    return (want, row, column, width, height) -> {
      final int flapColumn = width % 2 != 0 ? width / 2 : width / 2 - 1;
      want.put("flap", row == 0 && column == flapColumn ? flap : "none");
    };
  }
}
