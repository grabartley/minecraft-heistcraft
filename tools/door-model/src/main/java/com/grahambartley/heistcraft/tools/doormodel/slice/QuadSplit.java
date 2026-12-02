package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class QuadSplit {

  static final int QUAD = 8;
  static final int WINDOW = 4;
  private static final Set<String> V_REVERSED = Set.of("north", "south", "east", "west", "down");

  record Window(long index, Object start, Object end) {}

  private QuadSplit() {}

  static List<Object[]> spans(final Object lo, final Object hi) {
    final List<Object[]> spans = new ArrayList<>();
    if (Py.d(Py.sub(hi, lo)) <= QUAD) {
      spans.add(new Object[] {lo, hi});
      return spans;
    }
    final List<Object> edges = new ArrayList<>();
    edges.add(lo);
    for (long k = (long) Math.floor(Py.d(lo) / QUAD) + 1;
        k < (long) Math.ceil(Py.d(hi) / QUAD);
        k++) {
      edges.add(k * QUAD);
    }
    edges.add(hi);
    for (int i = 0; i + 1 < edges.size(); i++) {
      spans.add(new Object[] {edges.get(i), edges.get(i + 1)});
    }
    return spans;
  }

  static Window window(final Object lo, final Object hi, final boolean reversed) {
    final Object a = reversed ? Py.sub(16L, hi) : lo;
    final Object b = reversed ? Py.sub(16L, lo) : hi;
    final long index = (long) Math.floor(Py.d(a) / QUAD);
    final Object length = Py.sub(b, a);
    final Object fromCell = Py.sub(a, index * QUAD);
    final Object room = Py.sub((long) QUAD, length);
    final Object start = Py.d(fromCell) <= Py.d(room) ? fromCell : room;
    return new Window(index, start, Py.sub(Py.add(start, b), a));
  }

  static List<Object> uv(final String name, final List<Object> from, final List<Object> to) {
    final Faces.Axes axes = Faces.AXES.get(name);
    final boolean flat = name.equals("up") || name.equals("down");
    final int u = Faces.axis(axes.u());
    final int v = Faces.axis(flat ? "z" : "y");
    final Window wu = window(from.get(u), to.get(u), axes.uReversed());
    final Window wv = window(from.get(v), to.get(v), V_REVERSED.contains(name));
    final long high = WINDOW + QUAD;
    final List<Object> uv = new ArrayList<>();
    if ((wu.index() + wv.index()) % 2 != 0) {
      uv.add(Py.rounded(Py.sub(high, wu.start())));
      uv.add(Py.rounded(Py.sub(high, wv.start())));
      uv.add(Py.rounded(Py.sub(high, wu.end())));
      uv.add(Py.rounded(Py.sub(high, wv.end())));
    } else {
      uv.add(Py.rounded(Py.add((long) WINDOW, wu.start())));
      uv.add(Py.rounded(Py.add((long) WINDOW, wv.start())));
      uv.add(Py.rounded(Py.add((long) WINDOW, wu.end())));
      uv.add(Py.rounded(Py.add((long) WINDOW, wv.end())));
    }
    return uv;
  }

  @SuppressWarnings("unchecked")
  static Map<String, Object> faces(
      final Map<String, Object> faces,
      final List<Object> from,
      final List<Object> to,
      final boolean[][] ends) {
    final Map<String, Object> out = new LinkedHashMap<>();
    for (final Map.Entry<String, Object> entry : faces.entrySet()) {
      final Faces.Normal normal = Faces.NORMALS.get(entry.getKey());
      if (ends[Faces.axis(normal.axis())][normal.high() ? 1 : 0]) {
        final Map<String, Object> face = new LinkedHashMap<>();
        ((Map<String, Object>) entry.getValue())
            .forEach(
                (k, val) -> {
                  if (!k.equals("rotation")) {
                    face.put(k, val);
                  }
                });
        face.put("uv", uv(entry.getKey(), from, to));
        out.put(entry.getKey(), face);
      }
    }
    return out;
  }

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> split(
      final Map<String, Object> element, final Set<String> bordered) {
    final Map<String, Object> faces = (Map<String, Object>) element.get("faces");
    final boolean sampled =
        faces.values().stream().anyMatch(f -> Py.truthy(((Map<String, Object>) f).get("sampled")));
    if (sampled) {
      final Map<String, Object> stripped = new LinkedHashMap<>();
      faces.forEach(
          (name, f) -> {
            final Map<String, Object> copy = new LinkedHashMap<>((Map<String, Object>) f);
            copy.remove("sampled");
            stripped.put(name, copy);
          });
      final Map<String, Object> copy = new LinkedHashMap<>(element);
      copy.put("faces", stripped);
      return List.of(copy);
    }
    boolean any = false;
    boolean all = true;
    for (final Object f : faces.values()) {
      final boolean drawn = bordered.contains(((Map<String, Object>) f).get("texture"));
      any |= drawn;
      all &= drawn;
    }
    if (!any) {
      return List.of(element);
    }
    if (!all) {
      throw new IllegalStateException(
          "a cube mixes a bordered texture with another, so it cannot be split into quads");
    }
    return quads(element, faces);
  }

  private static List<Map<String, Object>> quads(
      final Map<String, Object> element, final Map<String, Object> faces) {
    @SuppressWarnings("unchecked")
    final List<Object> from = (List<Object>) element.get("from");
    @SuppressWarnings("unchecked")
    final List<Object> to = (List<Object>) element.get("to");
    final List<List<Object[]>> spans = new ArrayList<>();
    for (int k = 0; k < 3; k++) {
      spans.add(spans(from.get(k), to.get(k)));
    }
    final List<Map<String, Object>> out = new ArrayList<>();
    for (int i = 0; i < spans.get(0).size(); i++) {
      for (int j = 0; j < spans.get(1).size(); j++) {
        for (int k = 0; k < spans.get(2).size(); k++) {
          final Object[] x = spans.get(0).get(i);
          final Object[] y = spans.get(1).get(j);
          final Object[] z = spans.get(2).get(k);
          final List<Object> qf = List.of(x[0], y[0], z[0]);
          final List<Object> qt = List.of(x[1], y[1], z[1]);
          final int[] n = {i, j, k};
          final boolean[][] ends = new boolean[3][2];
          for (int a = 0; a < 3; a++) {
            ends[a][0] = n[a] == 0;
            ends[a][1] = n[a] == spans.get(a).size() - 1;
          }
          final Map<String, Object> quadFaces = faces(faces, qf, qt, ends);
          if (!quadFaces.isEmpty()) {
            final Map<String, Object> quad = new LinkedHashMap<>(element);
            quad.put("from", roundAll(qf));
            quad.put("to", roundAll(qt));
            quad.put("faces", quadFaces);
            out.add(quad);
          }
        }
      }
    }
    return out;
  }

  static List<Object> roundAll(final List<Object> values) {
    final List<Object> out = new ArrayList<>();
    for (final Object value : values) {
      out.add(Py.rounded(value));
    }
    return out;
  }
}
