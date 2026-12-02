package com.grahambartley.heistcraft.tools.doormodel.slice;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SwingPanel {

  private SwingPanel() {}

  public static Map<String, Object> panel(
      final String seg, final String slot, final boolean turned, final boolean framed) {
    final String texture = "#" + slot;
    final Map<String, Object> faces = new LinkedHashMap<>();
    faces.put("west", face(List.of(0L, 0L, 16L, 16L), texture));
    faces.put("east", face(List.of(16L, 0L, 0L, 16L), texture));
    if (turned) {
      ((Map<String, Object>) faces.get("west")).put("rotation", 90L);
      ((Map<String, Object>) faces.get("east")).put("rotation", 90L);
    }
    if (!framed) {
      faces.put("north", face(List.of(3L, 0L, 0L, 16L), texture));
      faces.put("south", face(List.of(0L, 0L, 3L, 16L), texture));
      if (seg.equals("bottom")) {
        final Map<String, Object> down = face(List.of(16L, 13L, 0L, 16L), texture);
        down.put("cullface", "down");
        faces.put("down", down);
      }
      if (seg.equals("top")) {
        final Map<String, Object> up = face(List.of(16L, 13L, 0L, 16L), texture);
        up.put("cullface", "up");
        faces.put("up", up);
      }
    }
    final Map<String, Object> panel = new LinkedHashMap<>();
    panel.put("from", List.of(0L, 0L, 0L));
    panel.put("to", List.of(3L, 16L, 16L));
    panel.put("faces", faces);
    return panel;
  }

  private static Map<String, Object> face(final List<Object> uv, final String texture) {
    final Map<String, Object> face = new LinkedHashMap<>();
    face.put("uv", uv);
    face.put("texture", texture);
    return face;
  }
}
