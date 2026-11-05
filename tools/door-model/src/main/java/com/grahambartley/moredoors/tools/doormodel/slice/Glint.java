package com.grahambartley.moredoors.tools.doormodel.slice;

import java.util.ArrayList;
import java.util.List;

public final class Glint {

  public static final String LONG = "@v:block/glass[2,2,5,5]^";
  public static final String SHORT = "@v:block/glass[12,12,14,14]^";

  public record Stroke(String material, int h, int v, int size) {}

  private Glint() {}

  public static List<Stroke> group(final int longCount, final int shortCount, final boolean thick) {
    final List<Stroke> strokes = new ArrayList<>();
    for (int k = 0; k < longCount; k++) {
      strokes.add(new Stroke(LONG, 3 * k, 3 * k, 3));
      if (thick) {
        strokes.add(new Stroke(LONG, 3 * k + 1, 3 * k, 3));
      }
    }
    for (int k = 0; k < shortCount; k++) {
      strokes.add(new Stroke(SHORT, 5 + 2 * k, 2 * k, 2));
    }
    return strokes;
  }
}
