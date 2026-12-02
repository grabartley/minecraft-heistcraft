package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.common.JsonCopy;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import com.grahambartley.heistcraft.tools.doormodel.slice.FaceClip;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class CellCut {

  private CellCut() {}

  public static Map<String, Object> clip(
      final Map<String, Object> element, final List<Object> lo, final List<Object> hi) {
    final List<Object> from = new ArrayList<>(Docs.list(element.get("from")));
    final List<Object> to = new ArrayList<>(Docs.list(element.get("to")));
    for (int k = 0; k < 3; k++) {
      if (Py.d(hi.get(k)) <= Py.d(from.get(k)) || Py.d(lo.get(k)) >= Py.d(to.get(k))) {
        if (!Py.eq(from.get(k), to.get(k))) {
          return null;
        }
      }
      final Object a = Corners.max(from.get(k), lo.get(k));
      final Object b = Corners.min(to.get(k), hi.get(k));
      from.set(k, a);
      to.set(k, b);
    }
    final Map<String, Object> out = JsonCopy.deep(element);
    out.put("from", from);
    out.put("to", to);
    for (final Map.Entry<String, Object> face : Docs.map(out.get("faces")).entrySet()) {
      final Map<String, Object> f = Docs.map(face.getValue());
      f.put(
          "uv",
          FaceClip.clip(
              face.getKey(),
              f,
              Docs.list(element.get("from")),
              Docs.list(element.get("to")),
              from,
              to));
    }
    return out;
  }

  public static Map<String, Object> clipAll(
      final Map<String, Object> doc, final List<Object> lo, final List<Object> hi) {
    final List<Object> kept = new ArrayList<>();
    for (final Object element : Docs.list(doc.getOrDefault("elements", List.of()))) {
      final Map<String, Object> cut = clip(Docs.map(element), lo, hi);
      if (cut != null) {
        kept.add(cut);
      }
    }
    final Map<String, Object> out = new java.util.LinkedHashMap<>(doc);
    out.put("elements", kept);
    return out;
  }
}
