package com.grahambartley.heistcraft.tools.doormodel.preview;

import java.util.List;
import java.util.Map;

@FunctionalInterface
public interface CellState {

  String DUTCH_DOOR = "dutch_door";
  String PET_DOOR = "pet_door";
  List<String> FLAPS = List.of("shut", "forward", "back");

  CellState NONE = (want, row, column, width, height) -> {};

  void add(Map<String, String> want, int row, int column, int width, int height);

  static CellState forStyle(final String style, final String flap) {
    return switch (style) {
      case DUTCH_DOOR -> dutchSplit();
      case PET_DOOR -> petFlap(flap);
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
      final int flapColumn = width / 2;
      want.put("flap", row == 0 && column == flapColumn ? flap : "none");
    };
  }
}
