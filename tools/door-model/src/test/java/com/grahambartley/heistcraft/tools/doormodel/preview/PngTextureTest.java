package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PngTextureTest {

  @TempDir Path root;

  @Test
  void readsSizeFromTheHeaderAndEmbedsTheFile() throws IOException {
    final Path png = root.resolve("strip.png");
    PreviewAssets.png(png, 16, 48);
    final Map<String, Object> texture = PngTexture.entry("heistcraft:block/strip", png, 3);
    assertEquals("strip", texture.get("name"));
    assertEquals("3", texture.get("id"));
    assertEquals(16L, texture.get("width"));
    assertEquals(48L, texture.get("height"));
    assertEquals(48L, texture.get("uv_height"));
    UUID.fromString((String) texture.get("uuid"));
    final String source = (String) texture.get("source");
    assertArrayEquals(
        Files.readAllBytes(png),
        Base64.getDecoder().decode(source.substring("data:image/png;base64,".length())));
  }

  @Test
  void floorsTheUvHeight() {
    final Path png = root.resolve("odd.png");
    PreviewAssets.png(png, 3, 2);
    assertEquals(10L, PngTexture.entry("odd", png, 0).get("uv_height"));
  }
}
