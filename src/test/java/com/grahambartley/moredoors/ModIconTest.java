package com.grahambartley.moredoors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ModIconTest {

  private static final Path SOURCE = Path.of("art/icon.sprite.txt");
  private static final Path MANIFEST = Path.of("src/main/resources/fabric.mod.json");
  private static final Path RESOURCE_ROOT = Path.of("src/main/resources");
  private static final String DECLARED_FIELD = "icon";
  private static final int SOURCE_CANVAS = 32;
  private static final int SHIPPED_CANVAS = 128;
  private static final int SCALE = SHIPPED_CANVAS / SOURCE_CANVAS;
  private static final String TRANSPARENT = ". ";

  private static Map<Character, Integer> palette;
  private static List<String> rows;
  private static int canvas;

  @BeforeAll
  static void parseSource() throws IOException {
    palette = new HashMap<>();
    rows = new ArrayList<>();
    canvas = SOURCE_CANVAS;
    for (String line : Files.readAllLines(SOURCE, StandardCharsets.UTF_8)) {
      if (line.startsWith("#")) {
        String body = line.substring(1).trim();
        int split = body.indexOf('=');
        if (split < 0) {
          continue;
        }
        String key = body.substring(0, split).trim();
        String value = body.substring(split + 1).trim();
        if (key.equals("canvas")) {
          canvas = Integer.parseInt(value);
        } else {
          palette.put(key.charAt(0), 0xFF000000 | Integer.parseInt(value, 16));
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
  }

  @Test
  void sourceDeclaresTheCanvasTheIconIsAuthoredAt() {
    assertEquals(SOURCE_CANVAS, canvas, "art/icon.sprite.txt declares an unexpected canvas");
  }

  @Test
  void sourceHasOneRowPerPixelRow() {
    assertEquals(canvas, rows.size(), "art/icon.sprite.txt has the wrong number of art rows");
  }

  @Test
  void everyCharacterInTheSourceIsInItsPalette() {
    for (int y = 0; y < rows.size(); y++) {
      String row = rows.get(y);
      assertTrue(
          row.length() <= canvas,
          "art/icon.sprite.txt row " + y + " is wider than its " + canvas + " pixel canvas");
      for (int x = 0; x < row.length(); x++) {
        char key = row.charAt(x);
        assertTrue(
            TRANSPARENT.indexOf(key) >= 0 || palette.containsKey(key),
            "art/icon.sprite.txt row "
                + y
                + " column "
                + x
                + " uses '"
                + key
                + "', not in palette");
      }
    }
  }

  @Test
  void shippedIconMatchesItsTextSourceScaledUp() throws IOException {
    BufferedImage shipped = ImageIO.read(declaredIconPath().toFile());
    assertEquals(SHIPPED_CANVAS, shipped.getWidth(), "the shipped icon is not 128 wide");
    assertEquals(SHIPPED_CANVAS, shipped.getHeight(), "the shipped icon is not 128 tall");
    for (int y = 0; y < SHIPPED_CANVAS; y++) {
      for (int x = 0; x < SHIPPED_CANVAS; x++) {
        assertEquals(
            sourcePixel(x / SCALE, y / SCALE),
            shipped.getRGB(x, y),
            "the shipped icon differs from art/icon.sprite.txt at " + x + "," + y);
      }
    }
  }

  @Test
  void manifestDeclaresAnIconThatExists() throws IOException {
    assertTrue(Files.isRegularFile(declaredIconPath()), "the declared icon path has no file");
  }

  private static Path declaredIconPath() throws IOException {
    JsonObject manifest =
        new Gson().fromJson(Files.readString(MANIFEST, StandardCharsets.UTF_8), JsonObject.class);
    assertTrue(manifest.has(DECLARED_FIELD), "fabric.mod.json declares no icon");
    return RESOURCE_ROOT.resolve(manifest.get(DECLARED_FIELD).getAsString());
  }

  private static int sourcePixel(int x, int y) {
    String row = rows.get(y);
    char key = x < row.length() ? row.charAt(x) : ' ';
    return TRANSPARENT.indexOf(key) >= 0 ? 0 : palette.get(key);
  }
}
