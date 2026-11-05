package com.grahambartley.moredoors.tools.doormodel.materials;

import com.grahambartley.moredoors.tools.common.JsonWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class MaterialsExport {

  private MaterialsExport() {}

  public static Map<String, Object> values() {
    final Map<String, Object> panels = new TreeMap<>();
    DoorMaterials.PANELS.forEach((style, panel) -> panels.put(style, "minecraft:" + panel));
    final Map<String, Object> glint = new LinkedHashMap<>();
    glint.put("long", DoorMaterials.GLINT_LONG);
    glint.put("short", DoorMaterials.GLINT_SHORT);
    final Map<String, Object> values = new LinkedHashMap<>();
    values.put("panels", panels);
    values.put("turned", DoorMaterials.TURNED.stream().sorted().toList());
    values.put("bordered", List.copyOf(DoorMaterials.BORDERED));
    values.put("dyes", DoorMaterials.DYES);
    values.put("glint", glint);
    return values;
  }

  public static void write(final Path file) {
    try {
      Files.createDirectories(file.toAbsolutePath().getParent());
      Files.writeString(file, JsonWriter.indented(values()) + "\n", StandardCharsets.UTF_8);
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
