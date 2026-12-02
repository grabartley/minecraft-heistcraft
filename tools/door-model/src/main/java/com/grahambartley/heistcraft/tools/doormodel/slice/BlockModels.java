package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.common.JsonWriter;
import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class BlockModels {

  private BlockModels() {}

  public static Map<String, Object> model(
      final List<Map<String, Object>> elements, final Slots slots, final String particle) {
    return model(elements, slots, particle, List.of());
  }

  public static Map<String, Object> model(
      final List<Map<String, Object>> elements,
      final Slots slots,
      final String particle,
      final Collection<String> bordered) {
    final Map<String, Object> textures = new LinkedHashMap<>();
    final Set<String> refs = new HashSet<>(bordered);
    slots
        .byTexture()
        .forEach(
            (texture, slot) -> {
              textures.put(slot, texture);
              if (DoorMaterials.BORDERED.contains(texture)) {
                refs.add("#" + slot);
              }
            });
    textures.put("particle", particle);
    final List<Object> quads = new ArrayList<>();
    for (final Map<String, Object> element : elements) {
      quads.addAll(QuadSplit.split(element, refs));
    }
    final Map<String, Object> model = new LinkedHashMap<>();
    model.put("ambientocclusion", false);
    model.put("textures", textures);
    model.put("elements", quads);
    return model;
  }

  public static Map<String, Object> parent(final String parent) {
    final Map<String, Object> doc = new LinkedHashMap<>();
    doc.put("parent", parent);
    return doc;
  }

  public static void write(final Path file, final Map<String, Object> doc) {
    writeText(file, JsonWriter.compact(doc) + "\n");
  }

  public static void writeIndented(final Path file, final Map<String, Object> doc) {
    writeText(file, JsonWriter.indented(doc) + "\n");
  }

  static void writeText(final Path file, final String text) {
    try {
      Files.createDirectories(file.getParent());
      Files.writeString(file, text, StandardCharsets.UTF_8);
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
