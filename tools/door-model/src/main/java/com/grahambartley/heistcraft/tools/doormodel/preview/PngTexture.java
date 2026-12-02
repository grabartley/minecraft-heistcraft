package com.grahambartley.heistcraft.tools.doormodel.preview;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class PngTexture {

  private PngTexture() {}

  public static Map<String, Object> entry(final String textureId, final Path png, final long id) {
    final byte[] raw = read(png);
    final ByteBuffer header = ByteBuffer.wrap(raw, 16, 8);
    final long width = Integer.toUnsignedLong(header.getInt());
    final long height = Integer.toUnsignedLong(header.getInt());
    final Map<String, Object> texture = new LinkedHashMap<>();
    texture.put("uuid", UUID.randomUUID().toString());
    texture.put("name", textureId.substring(textureId.lastIndexOf('/') + 1));
    texture.put("id", Long.toString(id));
    texture.put("source", "data:image/png;base64," + Base64.getEncoder().encodeToString(raw));
    texture.put("width", width);
    texture.put("height", height);
    texture.put("uv_width", 16L);
    texture.put("uv_height", Math.floorDiv(16 * height, width));
    texture.put("render_mode", "default");
    texture.put("render_sides", "auto");
    texture.put("particle", false);
    texture.put("visible", true);
    texture.put("internal", true);
    texture.put("saved", false);
    texture.put("path", "");
    texture.put("folder", "");
    texture.put("namespace", "");
    texture.put("relative_path", "");
    texture.put("frame_time", 1L);
    texture.put("frame_order_type", "loop");
    texture.put("frame_order", "");
    texture.put("frame_interpolate", false);
    texture.put("use_as_default", false);
    texture.put("layers_enabled", false);
    texture.put("sync_to_project", "");
    return texture;
  }

  private static byte[] read(final Path png) {
    try {
      return Files.readAllBytes(png);
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
