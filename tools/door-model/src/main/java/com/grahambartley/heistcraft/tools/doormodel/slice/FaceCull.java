package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class FaceCull {

  public static final Set<String> TRANSLUCENT =
      Set.of("minecraft:block/ice", "minecraft:block/glass");

  private FaceCull() {}

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> cull(
      final List<Map<String, Object>> elements, final Slots slots) {
    final Set<String> clear =
        slots.byTexture().entrySet().stream()
            .filter(entry -> TRANSLUCENT.contains(entry.getKey()))
            .map(entry -> "#" + entry.getValue())
            .collect(Collectors.toSet());
    final List<Map<String, Object>> flat =
        elements.stream().filter(e -> !e.containsKey("rotation")).toList();
    for (final Map<String, Object> a : flat) {
      final boolean aClear = looksClear(a, clear);
      final List<Map<String, Object>> others =
          flat.stream().filter(b -> b != a && (aClear || !looksClear(b, clear))).toList();
      final Map<String, Object> kept = new LinkedHashMap<>();
      for (final Map.Entry<String, Object> face : faces(a).entrySet()) {
        final String name = face.getKey();
        if (!buried(a, name, others) && !(aClear && onSeam(a, name))) {
          kept.put(name, face.getValue());
        }
      }
      a.put("faces", kept);
    }
    return new ArrayList<>(elements.stream().filter(e -> !faces(e).isEmpty()).toList());
  }

  @SuppressWarnings("unchecked")
  static boolean looksClear(final Map<String, Object> e, final Set<String> clear) {
    return faces(e).values().stream()
        .anyMatch(f -> clear.contains(((Map<String, Object>) f).get("texture")));
  }

  static boolean buried(
      final Map<String, Object> a, final String name, final List<Map<String, Object>> others) {
    final Faces.Normal normal = Faces.NORMALS.get(name);
    final int k = Faces.axis(normal.axis());
    final double p = Py.d(normal.high() ? to(a).get(k) : from(a).get(k));
    for (final Map<String, Object> b : others) {
      final double lo = Py.d(from(b).get(k));
      final double hi = Py.d(to(b).get(k));
      final boolean facing = normal.high() ? lo <= p && p < hi : lo < p && p <= hi;
      if (facing && covers(b, a, k)) {
        return true;
      }
    }
    return false;
  }

  static boolean onSeam(final Map<String, Object> e, final String name) {
    final Faces.Normal normal = Faces.NORMALS.get(name);
    if (normal.axis().equals("x")) {
      return false;
    }
    final int k = Faces.axis(normal.axis());
    return normal.high() ? Py.d(to(e).get(k)) == 16 : Py.d(from(e).get(k)) == 0;
  }

  private static boolean covers(
      final Map<String, Object> b, final Map<String, Object> a, final int k) {
    for (int i = 0; i < 3; i++) {
      if (i != k
          && !(Py.d(from(b).get(i)) <= Py.d(from(a).get(i))
              && Py.d(to(b).get(i)) >= Py.d(to(a).get(i)))) {
        return false;
      }
    }
    return true;
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> faces(final Map<String, Object> e) {
    return (Map<String, Object>) e.get("faces");
  }

  @SuppressWarnings("unchecked")
  private static List<Object> from(final Map<String, Object> e) {
    return (List<Object>) e.get("from");
  }

  @SuppressWarnings("unchecked")
  private static List<Object> to(final Map<String, Object> e) {
    return (List<Object>) e.get("to");
  }
}
