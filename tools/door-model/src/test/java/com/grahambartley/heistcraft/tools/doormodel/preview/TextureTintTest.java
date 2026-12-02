package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TextureTintTest {

  @ParameterizedTest
  @CsvSource({
    "0xFFC86432,255,128,0,0xFFC83200",
    "0x80FF8040,128,255,0,0x80808000",
    "0x00FFFFFF,0,0,0,0x00000000"
  })
  void multipliesEachChannelAndKeepsAlpha(
      final String argb, final int r, final int g, final int b, final String expected) {
    assertEquals(
        Long.decode(expected).intValue(),
        TextureTint.multiply(Long.decode(argb).intValue(), new int[] {r, g, b}));
  }

  private static String png(final int argb) throws IOException {
    final BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
    image.setRGB(0, 0, argb);
    final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    ImageIO.write(image, "png", bytes);
    return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes.toByteArray());
  }

  private static int pixel(final Object source) throws IOException {
    final String data = ((String) source).substring(((String) source).indexOf(',') + 1);
    return ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(data))).getRGB(0, 0);
  }

  @Test
  void tintsOnlyTheTexturesWhoseNameMatches() throws IOException {
    final List<Map<String, Object>> textures = new ArrayList<>();
    for (final String name : List.of("curtain_door_top_only", "oak_planks")) {
      final Map<String, Object> texture = new LinkedHashMap<>();
      texture.put("name", name);
      texture.put("source", png(0xFFC86432));
      textures.add(texture);
    }
    final Object plain = textures.get(1).get("source");
    TextureTint.apply(textures, "curtain_door_", new int[] {255, 128, 0});
    assertEquals(0xFFC83200, pixel(textures.get(0).get("source")));
    assertEquals(plain, textures.get(1).get("source"));
  }
}
