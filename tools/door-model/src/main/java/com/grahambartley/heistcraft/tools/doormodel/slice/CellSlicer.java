package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CellSlicer {

  private CellSlicer() {}

  public record Cell(
      long columnStart,
      long rowStart,
      boolean firstColumn,
      boolean lastColumn,
      boolean bottomRow,
      boolean topRow) {}

  private record Clipped(
      Map<String, Object> cube, List<Object> from, List<Object> to, Set<String> keep) {}

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> cut(
      final List<Map<String, Object>> cubes,
      final int longAxis,
      final int upAxis,
      final Cell cell,
      final Slots slots) {
    final long c0 = cell.columnStart();
    final long s0 = cell.rowStart();
    final List<Map<String, Object>> out = new ArrayList<>();
    final List<Clipped> clipped = new ArrayList<>();
    final List<Object> cellShift = new ArrayList<>(List.of(0L, 0L, 0L));
    cellShift.set(longAxis, c0);
    cellShift.set(upAxis, s0);
    for (final Map<String, Object> cube : cubes) {
      if (!"cube".equals(cube.getOrDefault("type", "cube"))
          || Boolean.FALSE.equals(cube.get("visibility"))) {
        continue;
      }
      final List<Object> from = new ArrayList<>((List<Object>) cube.get("from"));
      final List<Object> to = new ArrayList<>((List<Object>) cube.get("to"));
      final Set<String> wanted =
          cube.get("keep") instanceof List<?> named
              ? new HashSet<>((List<String>) named)
              : CubeElement.ALL_FACES;
      if (rotated(cube)) {
        final List<Object> o = (List<Object>) cube.get("origin");
        final double ol = Py.d(o.get(longAxis));
        final double oy = Py.d(o.get(upAxis));
        if (c0 <= ol && ol <= c0 + 16 && s0 <= oy && oy <= s0 + 16) {
          add(out, CubeElement.element(cube, from, to, wanted, slots, cellShift));
        }
        continue;
      }
      final Object[] ab =
          cut(
              from.get(longAxis),
              to.get(longAxis),
              c0,
              c0 + 16,
              cell.firstColumn(),
              cell.lastColumn());
      final Object[] cd =
          cut(from.get(upAxis), to.get(upAxis), s0, s0 + 16, cell.bottomRow(), cell.topRow());
      final double a = Py.d(ab[0]);
      final double b = Py.d(ab[1]);
      final double c = Py.d(cd[0]);
      final double d = Py.d(cd[1]);
      final boolean flatLong = Py.eq(from.get(longAxis), to.get(longAxis));
      final boolean flatUp = Py.eq(from.get(upAxis), to.get(upAxis));
      if (a > b || c > d || (a == b && !flatLong) || (c == d && !flatUp)) {
        continue;
      }
      if (b <= c0 && !flatLong && !cell.firstColumn()) {
        continue;
      }
      final List<Object> newFrom = new ArrayList<>(from);
      final List<Object> newTo = new ArrayList<>(to);
      newFrom.set(longAxis, ab[0]);
      newTo.set(longAxis, ab[1]);
      newFrom.set(upAxis, cd[0]);
      newTo.set(upAxis, cd[1]);
      final Set<String> keep = new HashSet<>(wanted);
      for (final String name : Faces.ORDER) {
        final Faces.Normal normal = Faces.NORMALS.get(name);
        final int k = Faces.axis(normal.axis());
        if (k == longAxis || k == upAxis) {
          final boolean seam =
              normal.high()
                  ? Py.d(newTo.get(k)) < Py.d(to.get(k))
                  : Py.d(newFrom.get(k)) > Py.d(from.get(k));
          if (seam) {
            keep.remove(name);
          }
        }
      }
      clipped.add(new Clipped(cube, newFrom, newTo, keep));
    }
    for (final Clipped piece : merged(clipped, List.of(longAxis, upAxis), cellShift)) {
      add(
          out,
          CubeElement.element(
              piece.cube(), piece.from(), piece.to(), piece.keep(), slots, cellShift));
    }
    return out;
  }

  private static List<Clipped> merged(
      final List<Clipped> pieces, final List<Integer> axes, final List<Object> shift) {
    final List<Clipped> out = new ArrayList<>(pieces);
    boolean joined = true;
    while (joined) {
      joined = false;
      for (int i = 0; i < out.size() && !joined; i++) {
        for (int j = i + 1; j < out.size() && !joined; j++) {
          for (final int axis : axes) {
            final Clipped one = joined(out.get(i), out.get(j), axis, shift);
            if (one != null) {
              out.set(i, one);
              out.remove(j);
              joined = true;
              break;
            }
          }
        }
      }
    }
    return out;
  }

  static Clipped joined(
      final Clipped a, final Clipped b, final int axis, final List<Object> shift) {
    if (!(NamedMaterial.parse((String) a.cube().getOrDefault("name", ""))
            instanceof NamedMaterial.Whole)
        || !rest(a.cube()).equals(rest(b.cube()))) {
      return null;
    }
    for (int k = 0; k < 3; k++) {
      if (k != axis
          && (!Py.eq(a.from().get(k), b.from().get(k)) || !Py.eq(a.to().get(k), b.to().get(k)))) {
        return null;
      }
    }
    final Clipped low = Py.d(a.from().get(axis)) <= Py.d(b.from().get(axis)) ? a : b;
    final Clipped high = low == a ? b : a;
    final double start = Py.d(low.from().get(axis)) - Py.d(shift.get(axis));
    final double end = Py.d(high.to().get(axis)) - Py.d(shift.get(axis));
    if (!Py.eq(low.to().get(axis), high.from().get(axis)) || start < 0 || end > 16) {
      return null;
    }
    final Set<String> keep = new HashSet<>();
    for (final String name : Faces.ORDER) {
      final Faces.Normal normal = Faces.NORMALS.get(name);
      if (Faces.axis(normal.axis()) != axis) {
        if (low.keep().contains(name) != high.keep().contains(name)) {
          return null;
        }
        if (low.keep().contains(name)) {
          keep.add(name);
        }
      } else if ((normal.high() ? high : low).keep().contains(name)) {
        keep.add(name);
      }
    }
    final List<Object> to = new ArrayList<>(low.to());
    to.set(axis, high.to().get(axis));
    return new Clipped(low.cube(), low.from(), to, keep);
  }

  private static Map<String, Object> rest(final Map<String, Object> cube) {
    final Map<String, Object> rest = new HashMap<>(cube);
    rest.keySet().removeAll(List.of("from", "to", "origin"));
    return rest;
  }

  @SuppressWarnings("unchecked")
  public static boolean rotated(final Map<String, Object> cube) {
    final Object rotation = cube.get("rotation");
    return Py.truthy(rotation) && ((List<Object>) rotation).stream().anyMatch(Py::truthy);
  }

  static Object[] cut(
      final Object lo,
      final Object hi,
      final long cellLo,
      final long cellHi,
      final boolean outerLo,
      final boolean outerHi) {
    final Object a = outerLo ? lo : (Py.d(lo) >= cellLo ? lo : (Object) cellLo);
    final Object b = outerHi ? hi : (Py.d(hi) <= cellHi ? hi : (Object) cellHi);
    return new Object[] {a, b};
  }

  private static void add(final List<Map<String, Object>> out, final Map<String, Object> element) {
    if (element != null) {
      out.add(element);
    }
  }
}
