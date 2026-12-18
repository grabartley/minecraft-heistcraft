package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;

public record LeafSize(int width, int height) {

  public static final int CELL = 16;
  public static final int WIDEST = 5;
  public static final int MIN_HEIGHT = 1;
  public static final int LOWEST_DOOR = 2;
  public static final int TALLEST = 5;

  public LeafSize {
    if (width < 1 || width > WIDEST || height < MIN_HEIGHT || height > TALLEST) {
      throw new IllegalArgumentException("No leaf is " + width + " wide and " + height + " high");
    }
  }

  public static List<LeafSize> all(final int lowest) {
    final List<LeafSize> sizes = new ArrayList<>();
    for (int width = 1; width <= WIDEST; width++) {
      for (int height = lowest; height <= TALLEST; height++) {
        sizes.add(new LeafSize(width, height));
      }
    }
    return sizes;
  }

  public double wide() {
    return (double) width * CELL;
  }

  public double high() {
    return (double) height * CELL;
  }

  public String id() {
    return width + "x" + height;
  }
}
