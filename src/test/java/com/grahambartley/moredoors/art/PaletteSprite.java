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
  private static final String HEX_DIGITS = "0123456789abcdefABCDEF";

  private final Map<Character, Integer> palette;
  private final List<String> rows;
  private final int canvas;
  private final Path source;

  private PaletteSprite(
      Map<Character, Integer> palette, List<String> rows, int canvas, Path source) {
    this.palette = palette;
    this.rows = rows;
    this.canvas = canvas;
    this.source = source;
  }

  public static PaletteSprite parse(Path source) throws IOException {
    Map<Character, Integer> palette = new HashMap<>();
    List<String> rows = new ArrayList<>();
    int canvas = DEFAULT_CANVAS;
    for (String line : Files.readAllLines(source, StandardCharsets.UTF_8)) {
      if (line.startsWith("#")) {
        String body = stripLeadingHashes(line).trim();
        int split = body.indexOf('=');
        if (split < 0) {
          continue;
        }
        String key = body.substring(0, split).trim();
        String value = firstWord(stripLeadingHashes(body.substring(split + 1).trim()));
        if (key.equals(CANVAS_KEY)) {
          canvas = canvasSize(value, source);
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
    PaletteSprite sprite = new PaletteSprite(palette, rows, canvas, source);
    sprite.validate();
    return sprite;
  }

  public int canvas() {
    return canvas;
  }

  List<String> rows() {
    return List.copyOf(rows);
  }

  boolean declares(char key) {
    return BLANKS.contains(key) || palette.containsKey(key);
  }

  public int pixelAt(int x, int y) {
    String row = rows.get(y);
    char key = x < row.length() ? row.charAt(x) : ' ';
    if (BLANKS.contains(key)) {
      return TRANSPARENT;
    }
    Integer colour = palette.get(key);
    if (colour == null) {
      throw new IllegalArgumentException(
          source + ": row " + y + " column " + x + ": '" + key + "' is not in the palette");
    }
    return colour;
  }

  private void validate() {
    if (rows.size() != canvas) {
      throw new IllegalArgumentException(
          source + ": expected " + canvas + " art rows, found " + rows.size());
    }
    for (int y = 0; y < rows.size(); y++) {
      if (rows.get(y).length() > canvas) {
        throw new IllegalArgumentException(
            source + ": row " + y + " is " + rows.get(y).length() + " wide, canvas is " + canvas);
      }
      for (int x = 0; x < rows.get(y).length(); x++) {
        pixelAt(x, y);
      }
    }
  }

  private static String stripLeadingHashes(String line) {
    int start = 0;
    while (start < line.length() && line.charAt(start) == '#') {
      start++;
    }
    return line.substring(start).stripLeading();
  }

  private static String firstWord(String value) {
    for (int i = 0; i < value.length(); i++) {
      if (Character.isWhitespace(value.charAt(i))) {
        return value.substring(0, i);
      }
    }
    return value;
  }

  private static char singleCharacter(String key, Path source) {
    if (key.length() != 1) {
      throw new IllegalArgumentException(
          source + ": palette key '" + key + "' is not one character");
    }
    return key.charAt(0);
  }

  private static int canvasSize(String value, Path source) {
    int size = digitsOnly(value) ? Integer.parseInt(value) : 0;
    if (size <= 0) {
      throw new IllegalArgumentException(
          source + ": canvas '" + value + "' is not a positive whole number");
    }
    return size;
  }

  private static int colour(String value, String key, Path source) {
    if ((value.length() != 6 && value.length() != 8) || !hexOnly(value)) {
      throw new IllegalArgumentException(
          source + ": palette value '" + value + "' for '" + key + "' is not RRGGBB or RRGGBBAA");
    }
    long packed = Long.parseLong(value, 16);
    return value.length() == 6 ? (int) (0xFF000000L | packed) : rotateAlphaToFront(packed);
  }

  private static boolean hexOnly(String value) {
    return value.chars().allMatch(c -> HEX_DIGITS.indexOf(c) >= 0);
  }

  private static boolean digitsOnly(String value) {
    return !value.isEmpty() && value.chars().allMatch(Character::isDigit);
  }

  private static int rotateAlphaToFront(long rgba) {
    return (int) (((rgba & 0xFF) << 24) | (rgba >>> 8));
  }
}
