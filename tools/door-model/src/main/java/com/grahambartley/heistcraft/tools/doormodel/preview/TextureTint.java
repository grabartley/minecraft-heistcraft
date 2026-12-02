package com.grahambartley.heistcraft.tools.doormodel.preview;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

public final class TextureTint {

  private static final String PNG_PREFIX = "data:image/png;base64,";

  private TextureTint() {}

  public static void apply(
      final List<Map<String, Object>> textures, final String namePart, final int[] rgb) {
    for (final Map<String, Object> texture : textures) {
      if (((String) texture.get("name")).contains(namePart)) {
        texture.put("source", PNG_PREFIX + tinted((String) texture.get("source"), rgb));
      }
    }
  }

  static String tinted(final String source, final int[] rgb) {
    final String data = source.substring(source.indexOf(',') + 1);
    try {
      final BufferedImage in =
          ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(data)));
      final BufferedImage out =
          new BufferedImage(in.getWidth(), in.getHeight(), BufferedImage.TYPE_INT_ARGB);
      for (int y = 0; y < in.getHeight(); y++) {
        for (int x = 0; x < in.getWidth(); x++) {
          out.setRGB(x, y, multiply(in.getRGB(x, y), rgb));
        }
      }
      final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      ImageIO.write(out, "png", bytes);
      return Base64.getEncoder().encodeToString(bytes.toByteArray());
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static int multiply(final int argb, final int[] rgb) {
    final int a = argb >>> 24;
    final int r = ((argb >> 16) & 0xff) * rgb[0] / 255;
    final int g = ((argb >> 8) & 0xff) * rgb[1] / 255;
    final int b = (argb & 0xff) * rgb[2] / 255;
    return (a << 24) | (r << 16) | (g << 8) | b;
  }
}
