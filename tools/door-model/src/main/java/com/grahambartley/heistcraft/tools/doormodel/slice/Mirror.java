package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Mirror {

  private Mirror() {}

  @SuppressWarnings("unchecked")
  public static Map<String, Object> z(final Map<String, Object> e) {
    final List<Object> from = (List<Object>) e.get("from");
    final List<Object> to = (List<Object>) e.get("to");
    final Map<String, Object> m = new LinkedHashMap<>();
    m.put("from", List.of(from.get(0), from.get(1), Py.rounded(Py.sub(16L, to.get(2)))));
    m.put("to", List.of(to.get(0), to.get(1), Py.rounded(Py.sub(16L, from.get(2)))));
    final Map<String, Object> faces = new LinkedHashMap<>();
    for (final Map.Entry<String, Object> entry :
        ((Map<String, Object>) e.get("faces")).entrySet()) {
      final String name = entry.getKey();
      final Map<String, Object> f = new LinkedHashMap<>((Map<String, Object>) entry.getValue());
      final List<Object> uv = (List<Object>) f.get("uv");
      final boolean flat = name.equals("up") || name.equals("down");
      final boolean quarterTurned =
          f.get("rotation") instanceof Number turn && Math.floorMod(turn.intValue(), 180) == 90;
      f.put(
          "uv",
          flat != quarterTurned
              ? new ArrayList<>(List.of(uv.get(0), uv.get(3), uv.get(2), uv.get(1)))
              : new ArrayList<>(List.of(uv.get(2), uv.get(1), uv.get(0), uv.get(3))));
      faces.put(name.equals("north") ? "south" : name.equals("south") ? "north" : name, f);
    }
    m.put("faces", faces);
    if (e.containsKey("rotation")) {
      final Map<String, Object> r = new LinkedHashMap<>((Map<String, Object>) e.get("rotation"));
      final List<Object> o = (List<Object>) r.get("origin");
      r.put("origin", List.of(o.get(0), o.get(1), Py.rounded(Py.sub(16L, o.get(2)))));
      if (!"z".equals(r.get("axis"))) {
        r.put("angle", Py.neg(r.get("angle")));
      }
      m.put("rotation", r);
    }
    return m;
  }
}
