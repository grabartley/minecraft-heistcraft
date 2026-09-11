package com.grahambartley.moredoors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.grahambartley.moredoors.art.PaletteSprite;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ModIconTest {

  private static final Path SOURCE = Path.of("art/icon.sprite.txt");
  private static final Path MANIFEST = Path.of("src/main/resources/fabric.mod.json");
  private static final Path RESOURCE_ROOT = Path.of("src/main/resources");
  private static final String DECLARED_FIELD = "icon";
  private static final int SOURCE_CANVAS = 32;
  private static final int SHIPPED_CANVAS = 512;

  private static PaletteSprite sprite;
  private static Path declaredIcon;
  private static BufferedImage shipped;

  @BeforeAll
  static void loadIcon() throws IOException {
    sprite = PaletteSprite.parse(SOURCE);
    JsonObject manifest =
        new Gson().fromJson(Files.readString(MANIFEST, StandardCharsets.UTF_8), JsonObject.class);
    assertTrue(manifest.has(DECLARED_FIELD), MANIFEST + " declares no " + DECLARED_FIELD);
    declaredIcon = RESOURCE_ROOT.resolve(manifest.get(DECLARED_FIELD).getAsString());
    if (Files.isRegularFile(declaredIcon)) {
      shipped = ImageIO.read(declaredIcon.toFile());
    }
  }

  private static List<Arguments> sourceRows() throws IOException {
    List<Arguments> rows = new ArrayList<>();
    List<String> art = PaletteSprite.parse(SOURCE).rows();
    for (int y = 0; y < art.size(); y++) {
      rows.add(Arguments.of(y, art.get(y)));
    }
    return rows;
  }

  @Test
  void manifestDeclaresAnIconThatExists() {
    assertTrue(Files.isRegularFile(declaredIcon), declaredIcon + " is declared but has no file");
  }

  @Test
  void sourceIsAuthoredAtTheCanvasTheIconIsJudgedAt() {
    assertEquals(SOURCE_CANVAS, sprite.canvas(), SOURCE + " declares an unexpected canvas");
  }

  @Test
  void sourceHasOneRowPerPixelRow() {
    assertEquals(sprite.canvas(), sprite.rows().size(), SOURCE + " has the wrong number of rows");
  }

  @ParameterizedTest(name = "row {0} fits the canvas")
  @MethodSource("sourceRows")
  void noRowIsWiderThanTheCanvas(int y, String row) {
    assertTrue(
        row.length() <= sprite.canvas(),
        SOURCE + " row " + y + " is " + row.length() + " wide, canvas is " + sprite.canvas());
  }

  @ParameterizedTest(name = "row {0} uses only declared colours")
  @MethodSource("sourceRows")
  void everyCharacterIsInThePalette(int y, String row) {
    for (int x = 0; x < row.length(); x++) {
      assertTrue(
          sprite.declares(row.charAt(x)),
          SOURCE + " row " + y + " column " + x + " uses '" + row.charAt(x) + "', not in palette");
    }
  }

  @Test
  void shippedIconIsDecodableAtTheSizeTheFamilyShips() {
    assertNotNull(shipped, declaredIcon + " could not be decoded as an image");
    assertEquals(SHIPPED_CANVAS, shipped.getWidth(), declaredIcon + " has an unexpected width");
    assertEquals(SHIPPED_CANVAS, shipped.getHeight(), declaredIcon + " has an unexpected height");
  }

  @Test
  void shippedIconMatchesItsTextSourceScaledUp() {
    assertNotNull(shipped, declaredIcon + " could not be decoded as an image");
    int scale = SHIPPED_CANVAS / sprite.canvas();
    for (int y = 0; y < SHIPPED_CANVAS; y++) {
      for (int x = 0; x < SHIPPED_CANVAS; x++) {
        assertEquals(
            sprite.pixelAt(x / scale, y / scale),
            shipped.getRGB(x, y),
            declaredIcon + " differs from " + SOURCE + " at " + x + "," + y);
      }
    }
  }
}
