package com.grahambartley.heistcraft.tools.doormodel.compose;

public record Bay(Span along, Span up, int column, int row, int columns, int rows) {

  public boolean matches(final String which) {
    return switch (which) {
      case "all" -> true;
      case "top" -> row == rows - 1;
      case "bottom" -> row == 0;
      case "upper" -> row > 0;
      case "lower" -> row < rows - 1;
      default -> throw new IllegalArgumentException("No bays are called " + which);
    };
  }
}
