package com.grahambartley.heistcraft.tools.doormodel.hardware;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

public final class HardwareSheet {

  record Ramp(String light, String base, String mid, String dark) {}

  static final Map<String, Ramp> RAMPS = ramps();
  static final List<String> KINDS = List.of("bevel", "flat", "stud", "rough");
  static final int SIZE = 64;
  static final int SWATCH = 8;

  private HardwareSheet() {}

  public static BufferedImage draw() {
    final BufferedImage sheet = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
    final PythonRandom rng = new PythonRandom(7);
    int row = 0;
    for (final Ramp ramp : RAMPS.values()) {
      for (int col = 0; col < KINDS.size(); col++) {
        final String kind = KINDS.get(col);
        for (int y = 0; y < SWATCH; y++) {
          for (int x = 0; x < SWATCH; x++) {
            sheet.setRGB(col * SWATCH + x, row * SWATCH + y, argb(colour(kind, ramp, x, y, rng)));
          }
        }
      }
      row++;
    }
    return sheet;
  }

  public static boolean write(final Path file) {
    final BufferedImage sheet = draw();
    try {
      if (Files.exists(file) && samePixels(sheet, ImageIO.read(file.toFile()))) {
        return false;
      }
      Files.createDirectories(file.toAbsolutePath().getParent());
      ImageIO.write(sheet, "png", file.toFile());
      return true;
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static boolean samePixels(final BufferedImage a, final BufferedImage b) {
    if (b == null || a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) {
      return false;
    }
    for (int y = 0; y < a.getHeight(); y++) {
      for (int x = 0; x < a.getWidth(); x++) {
        if (a.getRGB(x, y) != b.getRGB(x, y)) {
          return false;
        }
      }
    }
    return true;
  }

  static String colour(
      final String kind, final Ramp r, final int x, final int y, final PythonRandom rng) {
    String c = r.base();
    if (kind.equals("bevel") || kind.equals("stud")) {
      if (x == 0 || y == 0) {
        c = r.light();
      } else if (x == 7 || y == 7) {
        c = r.dark();
      } else if (x == 6 || y == 6) {
        c = r.mid();
      }
    }
    if (kind.equals("stud")) {
      c = r.dark();
      final boolean inner = 2 <= x && x <= 5 && 2 <= y && y <= 5;
      if (inner) {
        c = r.base();
      }
      if ((x == 2 || x == 3) && (y == 2 || y == 3)) {
        c = r.light();
      }
      if ((x == 5 || y == 5) && inner) {
        c = r.mid();
      }
    }
    if (kind.equals("rough")) {
      final String last = rng.random() < .3 ? r.light() : r.dark();
      c = rng.choice(List.of(r.base(), r.base(), r.mid(), r.mid(), last));
    }
    return c;
  }

  static int argb(final String hex) {
    return 0xff000000 | Integer.parseInt(hex.substring(1), 16);
  }

  private static Map<String, Ramp> ramps() {
    final Map<String, Ramp> ramps = new LinkedHashMap<>();
    ramps.put("iron", new Ramp("#E4E7EA", "#B4B9BE", "#8C9196", "#5D6166"));
    ramps.put("darkiron", new Ramp("#6E7377", "#4A4E52", "#36393D", "#222427"));
    ramps.put("gold", new Ramp("#FFF0A0", "#F2C53D", "#C98F1E", "#8C5A11"));
    ramps.put("copper", new Ramp("#F2B28C", "#D67E52", "#A85A36", "#6E3820"));
    ramps.put("brass", new Ramp("#F5E08A", "#CFA840", "#9E7A28", "#655018"));
    ramps.put("bronze", new Ramp("#C9A06A", "#96703F", "#6E4F2B", "#46311A"));
    ramps.put("netherite", new Ramp("#6B6468", "#4A4346", "#352F31", "#1F1B1C"));
    return java.util.Collections.unmodifiableMap(ramps);
  }
}
