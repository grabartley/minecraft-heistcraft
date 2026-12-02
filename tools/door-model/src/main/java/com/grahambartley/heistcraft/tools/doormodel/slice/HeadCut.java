package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HeadCut {

  private HeadCut() {}

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> apply(
      final List<Map<String, Object>> elements, final double head) {
    final double line = 16 * (1 - head);
    final List<Map<String, Object>> out = new ArrayList<>();
    for (final Map<String, Object> e : elements) {
      if (Py.d(((List<Object>) e.get("to")).get(1)) <= line + 1e-6) {
        final Map<String, Object> faces = new LinkedHashMap<>((Map<String, Object>) e.get("faces"));
        faces.remove("down");
        e.put("faces", faces);
      }
      if (!((Map<String, Object>) e.get("faces")).isEmpty()) {
        out.add(e);
      }
    }
    return out;
  }
}
