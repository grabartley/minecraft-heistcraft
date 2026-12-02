package com.grahambartley.heistcraft.tools.structures.template;

public record Fixture(String kind, Pos pos, String facing, String metal, int width, int height) {

  public static Fixture at(final String kind, final Pos pos) {
    return new Fixture(kind, pos, null, null, 0, 0);
  }

  public Fixture moved(final Pos to) {
    return new Fixture(kind, to, facing, metal, width, height);
  }
}
