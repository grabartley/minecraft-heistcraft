package com.grahambartley.heistcraft.tools.doormodel.preview;

import java.util.ArrayList;
import java.util.List;

public record Size(int width, int height) {

  public static Size parse(final String text) {
    final String[] parts = text.split("x", -1);
    if (parts.length != 2) {
      throw new IllegalArgumentException("A size reads WIDTHxHEIGHT, such as 2x3, not " + text);
    }
    return new Size(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()));
  }

  public static List<Size> parseList(final String text) {
    final List<Size> sizes = new ArrayList<>();
    for (final String size : text.split(",", -1)) {
      sizes.add(parse(size));
    }
    return sizes;
  }
}
