package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class FaceClip {

  private FaceClip() {}

  @SuppressWarnings("unchecked")
  public static List<Object> clip(
      final String name,
      final Map<String, Object> face,
      final List<Object> from,
      final List<Object> to,
      final List<Object> newFrom,
      final List<Object> newTo) {
    final List<Object> uv = new ArrayList<>((List<Object>) face.get("uv"));
    final Faces.Axes axes = Faces.AXES.get(name);
    final boolean flat = name.equals("up") || name.equals("down");
    final String vAxis = flat ? "z" : "y";
    final boolean vReversed = !flat;
    clipAxis(uv, axes.u(), axes.uReversed(), 0, 2, from, to, newFrom, newTo);
    clipAxis(uv, vAxis, vReversed, 1, 3, from, to, newFrom, newTo);
    return uv;
  }

  private static void clipAxis(
      final List<Object> uv,
      final String axis,
      final boolean reversed,
      final int i,
      final int j,
      final List<Object> from,
      final List<Object> to,
      final List<Object> newFrom,
      final List<Object> newTo) {
    final int k = Faces.axis(axis);
    final Object size = Py.sub(to.get(k), from.get(k));
    if (Py.d(size) == 0) {
      return;
    }
    double s = Py.d(Py.sub(newFrom.get(k), from.get(k))) / Py.d(size);
    double e = Py.d(Py.sub(newTo.get(k), from.get(k))) / Py.d(size);
    if (reversed) {
      final double s0 = s;
      s = 1 - e;
      e = 1 - s0;
    }
    final Object a = uv.get(i);
    final Object b = uv.get(j);
    final Object span = Py.sub(b, a);
    uv.set(i, Py.d(a) + Py.d(span) * s);
    uv.set(j, Py.d(a) + Py.d(span) * e);
  }
}
