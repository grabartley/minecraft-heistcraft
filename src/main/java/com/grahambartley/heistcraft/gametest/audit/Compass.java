package com.grahambartley.heistcraft.gametest.audit;

public final class Compass {

  private static final String[] ROUND = {"north", "east", "south", "west"};
  private static final int QUARTERS = 4;

  private Compass() {}

  public static boolean isFlat(final String direction) {
    return indexOf(direction) >= 0;
  }

  private static int indexOf(final String direction) {
    for (int index = 0; index < QUARTERS; index++) {
      if (ROUND[index].equals(direction)) {
        return index;
      }
    }
    return -1;
  }

  public static String turned(final String direction, final int quarters) {
    final int index = indexOf(direction);
    return index < 0 ? direction : ROUND[Math.floorMod(index + quarters, QUARTERS)];
  }

  public static String opposite(final String direction) {
    return switch (direction) {
      case "up" -> "down";
      case "down" -> "up";
      default -> turned(direction, 2);
    };
  }

  public static int dx(final String direction) {
    return switch (direction) {
      case "east" -> 1;
      case "west" -> -1;
      default -> 0;
    };
  }

  public static int dy(final String direction) {
    return switch (direction) {
      case "up" -> 1;
      case "down" -> -1;
      default -> 0;
    };
  }

  public static int dz(final String direction) {
    return switch (direction) {
      case "south" -> 1;
      case "north" -> -1;
      default -> 0;
    };
  }
}
