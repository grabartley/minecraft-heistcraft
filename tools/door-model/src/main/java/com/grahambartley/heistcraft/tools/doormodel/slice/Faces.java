package com.grahambartley.heistcraft.tools.doormodel.slice;

import java.util.List;
import java.util.Map;

public final class Faces {

  public record Axes(String u, boolean uReversed, String v) {}

  public record Normal(String axis, boolean high) {}

  public static final List<String> ORDER = List.of("north", "south", "east", "west", "up", "down");

  public static final Map<String, Axes> AXES =
      Map.of(
          "north", new Axes("x", true, "y"),
          "south", new Axes("x", false, "y"),
          "east", new Axes("z", true, "y"),
          "west", new Axes("z", false, "y"),
          "up", new Axes("x", false, "z"),
          "down", new Axes("x", false, "z"));

  public static final Map<String, Normal> NORMALS =
      Map.of(
          "north", new Normal("z", false),
          "south", new Normal("z", true),
          "west", new Normal("x", false),
          "east", new Normal("x", true),
          "down", new Normal("y", false),
          "up", new Normal("y", true));

  public static final List<String> NORMAL_ORDER =
      List.of("north", "south", "west", "east", "down", "up");

  private Faces() {}

  public static int axis(final String name) {
    return switch (name) {
      case "x" -> 0;
      case "y" -> 1;
      case "z" -> 2;
      default -> throw new IllegalArgumentException("Not an axis: " + name);
    };
  }
}
