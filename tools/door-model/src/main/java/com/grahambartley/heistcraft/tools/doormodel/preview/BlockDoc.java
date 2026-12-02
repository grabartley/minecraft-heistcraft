package com.grahambartley.heistcraft.tools.doormodel.preview;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BlockDoc {

  private BlockDoc() {}

  public static Map<String, Object> of(final String texture) {
    final Map<String, Object> faces = new LinkedHashMap<>();
    for (final String side : YTurn.FACES) {
      final Map<String, Object> face = new LinkedHashMap<>();
      face.put("uv", Docs.numbers(0L, 0L, 16L, 16L));
      face.put("texture", "#all");
      faces.put(side, face);
    }
    final Map<String, Object> cube = new LinkedHashMap<>();
    cube.put("from", Docs.numbers(0L, 0L, 0L));
    cube.put("to", Docs.numbers(16L, 16L, 16L));
    cube.put("faces", faces);
    final Map<String, Object> textures = new LinkedHashMap<>();
    textures.put("all", texture);
    final List<Object> elements = new ArrayList<>();
    elements.add(cube);
    final Map<String, Object> doc = new LinkedHashMap<>();
    doc.put("textures", textures);
    doc.put("elements", elements);
    return doc;
  }
}
