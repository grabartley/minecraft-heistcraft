package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class MaterialFaces {

  private static final Map<String, int[]> FACE_SIZE =
      Map.of(
          "north", new int[] {0, 1},
          "south", new int[] {0, 1},
          "east", new int[] {2, 1},
          "west", new int[] {2, 1},
          "up", new int[] {0, 2},
          "down", new int[] {0, 2});

  private MaterialFaces() {}

  public static Map<String, Object> faces(
      final NamedMaterial material,
      final List<Object> from,
      final List<Object> to,
      final Set<String> keep,
      final Slots slots,
      final List<Object> shift) {
    final Map<String, Object> faces = new LinkedHashMap<>();
    final int thinnest = thinnest(from, to);
    for (final String name : Faces.ORDER) {
      if (!keep.contains(name)) {
        continue;
      }
      if (material instanceof NamedMaterial.Window window
          && window.sampled()
          && Faces.axis(Faces.NORMALS.get(name).axis()) != thinnest) {
        continue;
      }
      final int a = FACE_SIZE.get(name)[0];
      final int b = FACE_SIZE.get(name)[1];
      final Object w = Py.sub(to.get(a), from.get(a));
      final Object h = Py.sub(to.get(b), from.get(b));
      if (Py.d(w) <= 0 || Py.d(h) <= 0) {
        continue;
      }
      final Map<String, Object> face = new LinkedHashMap<>();
      final List<Object> uv;
      final String slot;
      switch (material) {
        case NamedMaterial.Swatch swatch -> {
          slot = slots.slot(NamedMaterial.HARDWARE);
          final Object[] us = span((long) swatch.kind() * 2, w);
          final Object[] vs = span((long) swatch.metal() * 2, h);
          uv = List.of(us[0], vs[0], us[1], vs[1]);
        }
        case NamedMaterial.Window window -> {
          slot = slots.slot(window.texture());
          uv = window.sampled() ? sampledUv(name, window.area()) : boxed(window.area());
        }
        case NamedMaterial.Whole whole -> {
          slot = slots.slot(whole.texture());
          uv = wholeUv(whole, Faces.AXES.get(name).uReversed(), from, to, shift, a, b, w, h);
        }
      }
      face.put("uv", QuadSplit.roundAll(uv));
      face.put("texture", "#" + slot);
      if (material instanceof NamedMaterial.Window window && window.sampled()) {
        face.put("sampled", true);
      }
      if (material instanceof NamedMaterial.Whole whole && whole.turned()) {
        face.put("rotation", 90L);
      }
      if (material instanceof NamedMaterial.Whole whole && whole.dyed()) {
        face.put("tintindex", NamedMaterial.DYE_TINT);
      }
      faces.put(name, face);
    }
    return faces;
  }

  static Object[] span(final long start, final Object size) {
    final double s = Py.d(size);
    if (4 <= s && s < 8) {
      return new Object[] {start, start + 2};
    }
    return new Object[] {start + 0.75, start + 1.25};
  }

  static List<Object> sampledUv(final String name, final double[] area) {
    double u0 = area[0];
    double v0 = area[1];
    double u1 = area[2];
    double v1 = area[3];
    if (Faces.AXES.get(name).uReversed()) {
      final double t = u0;
      u0 = u1;
      u1 = t;
    }
    if (name.equals("down")) {
      final double t = v0;
      v0 = v1;
      v1 = t;
    }
    return List.of(u0, v0, u1, v1);
  }

  static List<Object> wholeUv(
      final NamedMaterial.Whole whole,
      final boolean reversed,
      final List<Object> from,
      final List<Object> to,
      final List<Object> shift,
      final int a,
      final int b,
      final Object w,
      final Object h) {
    final Object u0 = Py.mod(Py.sub(from.get(a), shift.get(a)), 16L);
    final Object v0;
    if (b == 1) {
      final Object m = Py.mod(Py.sub(to.get(b), shift.get(b)), 16L);
      v0 = Py.sub(16L, Py.truthy(m) ? m : 16L);
    } else {
      v0 = Py.mod(Py.sub(from.get(b), shift.get(b)), 16L);
    }
    final Object uEnd = min16(Py.add(u0, w));
    final Object vEnd = min16(Py.add(v0, h));
    final Object left = reversed ? Py.sub(16L, uEnd) : u0;
    final Object right = reversed ? Py.sub(16L, u0) : uEnd;
    if (whole.turned()) {
      return List.of(vEnd, Py.sub(16L, right), v0, Py.sub(16L, left));
    }
    return List.of(left, v0, right, vEnd);
  }

  private static Object min16(final Object value) {
    return Py.d(value) <= 16 ? value : 16L;
  }

  private static List<Object> boxed(final double[] area) {
    final List<Object> uv = new ArrayList<>();
    for (final double value : area) {
      uv.add(value);
    }
    return uv;
  }

  private static int thinnest(final List<Object> from, final List<Object> to) {
    int best = 0;
    double size = Double.MAX_VALUE;
    for (int k = 0; k < 3; k++) {
      final double s = Py.d(Py.sub(to.get(k), from.get(k)));
      if (s < size) {
        size = s;
        best = k;
      }
    }
    return best;
  }
}
