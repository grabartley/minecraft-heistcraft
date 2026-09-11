package com.grahambartley.moredoors.art;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PaletteSprite {

  public static final int TRANSPARENT = 0x00000000;

  private static final int DEFAULT_CANVAS = 16;
  private static final Set<Character> BLANKS = Set.of('.', ' ');
  private static final String CANVAS_KEY = "canvas";

  private final Map<Character, Integer> palette;
  private final List<String> rows;
  private final int canvas;

  private PaletteSprite(Map<Character, Integer> palette, List<String> rows, int canvas) {
    this.palette = palette;
    this.rows = rows;
    this.canvas = canvas;
  }

  public static PaletteSprite parse(Path source) throws IOException {
    Map<Character, Integer> palette = new HashMap<>();
    List<String> rows = new ArrayList<>();
    int canvas = DEFAULT_CANVAS;
    for (String line : Files.readAllLines(source, StandardCharsets.UTF_8)) {
      if (line.startsWith("#")) {
        String body = line.substring(1).trim();
        int split = body.indexOf('=');
        if (split < 0) {
          continue;
        }
        String key = body.substring(0, split).trim();
        String value = firstWord(body.substring(split + 1).trim());
        if (key.equals(CANVAS_KEY)) {
          canvas = Integer.parseInt(value);
        } else {
          palette.put(singleCharacter(key, source), colour(value, key, source));
        }
        continue;
      }
      if (!line.isBlank() || !rows.isEmpty()) {
        rows.add(line);
      }
    }
    while (!rows.isEmpty() && rows.get(rows.size() - 1).isBlank()) {
      rows.remove(rows.size() - 1);
    }
    return new PaletteSprite(palette, rows, canvas);
  }

  public int canvas() {
    return canvas;
  }

  public List<String> rows() {
    return List.copyOf(rows);
  }

  public boolean declares(char key) {
    return BLANKS.contains(key) || palette.containsKey(key);
  }

  public int pixelAt(int x, int y) {
    String row = rows.get(y);
    char key = x < row.length() ? row.charAt(x) : ' ';
    return BLANKS.contains(key) ? TRANSPARENT : palette.get(key);
  }

  private static String firstWord(String value) {
    int space = value.indexOf(' ');
    return space < 0 ? value : value.substring(0, space);
  }

  private static char singleCharacter(String key, Path source) {
    if (key.length() != 1) {
      throw new IllegalArgumentException(
          source + ": palette key '" + key + "' is not one character");
    }
    return key.charAt(0);
  }

  private static int colour(String value, String key, Path source) {
    String hex = value.startsWith("#") ? value.substring(1) : value;
    if (hex.length() != 6 && hex.length() != 8) {
      throw new IllegalArgumentException(
          source + ": palette value '" + value + "' for '" + key + "' is not RRGGBB or RRGGBBAA");
    }
    long packed = Long.parseLong(hex, 16);
    return hex.length() == 6 ? (int) (0xFF000000L | packed) : rotateAlphaToFront(packed);
  }

  private static int rotateAlphaToFront(long rgba) {
    return (int) (((rgba & 0xFF) << 24) | (rgba >>> 8));
  }
}
