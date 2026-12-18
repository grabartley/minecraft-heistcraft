package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CellSlicer {

  public static final Map<String, Long> SEGMENTS = ordered("bottom", 0L, "middle", 16L, "top", 32L);
  public static final Map<String, Long> COLUMNS =
      ordered("first", 0L, "inner", 16L, "last", 32L, "only", 64L);

  private CellSlicer() {}

  public record Cell(
      long columnStart,
      long rowStart,
      boolean firstColumn,
      boolean lastColumn,
      boolean bottomRow,
      boolean topRow) {}

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> cell(
      final Project project,
      final String seg,
      final String col,
      final String along,
      final Slots slots) {
    final int longAxis = Faces.axis(along);
    final boolean only = col.equals("only");
    final List<Map<String, Object>> band = new ArrayList<>();
    for (final Map<String, Object> cube : project.elements()) {
      if (cube.get("from") instanceof List<?> from && (Py.d(from.get(longAxis)) >= 56) == only) {
        band.add(cube);
      }
    }
    return cut(
        band,
        project.textures(),
        longAxis,
        1,
        new Cell(
            COLUMNS.get(col),
            SEGMENTS.get(seg),
            col.equals("first") || only,
            col.equals("last") || only,
            seg.equals("bottom"),
            seg.equals("top")),
        slots);
  }

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> cut(
      final List<Map<String, Object>> cubes,
      final List<Project.Texture> textures,
      final int longAxis,
      final int upAxis,
      final Cell cell,
      final Slots slots) {
    final long c0 = cell.columnStart();
    final long s0 = cell.rowStart();
    final List<Map<String, Object>> out = new ArrayList<>();
    for (final Map<String, Object> cube : cubes) {
      if (!"cube".equals(cube.getOrDefault("type", "cube"))
          || Boolean.FALSE.equals(cube.get("visibility"))) {
        continue;
      }
      final List<Object> from = new ArrayList<>((List<Object>) cube.get("from"));
      final List<Object> to = new ArrayList<>((List<Object>) cube.get("to"));
      final List<Object> shift = new ArrayList<>(List.of(0L, 0L, 0L));
      shift.set(longAxis, c0);
      shift.set(upAxis, s0);
      final Set<String> wanted =
          cube.get("keep") instanceof List<?> named
              ? new HashSet<>((List<String>) named)
              : CubeElement.ALL_FACES;
      if (rotated(cube)) {
        final List<Object> o = (List<Object>) cube.get("origin");
        final double ol = Py.d(o.get(longAxis));
        final double oy = Py.d(o.get(upAxis));
        if (c0 <= ol && ol <= c0 + 16 && s0 <= oy && oy <= s0 + 16) {
          add(out, CubeElement.element(cube, textures, from, to, wanted, slots, shift));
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
      add(out, CubeElement.element(cube, textures, newFrom, newTo, keep, slots, shift));
    }
    return out;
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

  private static Map<String, Long> ordered(final Object... pairs) {
    final Map<String, Long> map = new LinkedHashMap<>();
    for (int i = 0; i < pairs.length; i += 2) {
      map.put((String) pairs[i], (Long) pairs[i + 1]);
    }
    return java.util.Collections.unmodifiableMap(map);
  }
}
