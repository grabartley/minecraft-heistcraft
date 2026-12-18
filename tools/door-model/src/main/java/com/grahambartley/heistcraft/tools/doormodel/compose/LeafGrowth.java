package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

public record LeafGrowth(LeafGrowth.Axis rows, LeafGrowth.Axis columns) {

  public static final int UP = 1;
  public static final int ALONG = 2;
  static final String FIXED = "fixed";
  static final double SHORTEST = LeafSize.CELL / 2.0;

  public record Axis(List<List<Integer>> seams, boolean repeats) {

    public static final Axis NONE = new Axis(List.of(), false);

    public Axis {
      seams = seams.stream().map(List::copyOf).toList();
    }

    public List<Integer> all() {
      return seams.stream().flatMap(List::stream).sorted().toList();
    }

    public int cell(final int seam) {
      return repeats ? seam - 1 : seam;
    }
  }

  public static LeafGrowth of(
      final List<Map<String, Object>> cubes,
      final LeafLayout layout,
      final Set<Integer> heldColumnSeams) {
    final LeafSize size = layout.size();
    final Axis rows =
        size.height() == LeafSize.TALLEST
            ? axis(
                cubes,
                LeafLayout.between(layout.openingUp(), layout.rails()).reversed(),
                UP,
                size.height(),
                Set.of())
            : Axis.NONE;
    final Axis columns =
        size.width() == LeafSize.WIDEST
            ? axis(
                cubes,
                LeafLayout.between(layout.openingAlong(), layout.mullions()),
                ALONG,
                size.width(),
                heldColumnSeams)
            : Axis.NONE;
    return new LeafGrowth(rows, columns);
  }

  static Map<String, Object> fixed(final Map<String, Object> cube) {
    final Map<String, Object> fixed = new LinkedHashMap<>(cube);
    fixed.put(FIXED, true);
    return fixed;
  }

  static Axis axis(
      final List<Map<String, Object>> cubes,
      final List<Span> panels,
      final int axis,
      final int cells,
      final Set<Integer> held) {
    final List<List<Integer>> seams = new ArrayList<>();
    for (final Span panel : panels) {
      final List<Integer> clean = new ArrayList<>();
      for (int seam = 1; seam < cells; seam++) {
        final double at = seam * (double) LeafSize.CELL;
        if (at > panel.from()
            && at < panel.to()
            && !held.contains(seam)
            && clean(cubes, at, axis)) {
          clean.add(seam);
        }
      }
      if (!clean.isEmpty()) {
        seams.add(clean);
      }
    }
    if (!seams.isEmpty()) {
      return new Axis(seams, false);
    }
    final int middle = cells / 2;
    final int repeated =
        IntStream.range(1, cells - 1)
            .boxed()
            .min(
                Comparator.comparingLong((Integer cell) -> fixedIn(cubes, cell, axis))
                    .thenComparingInt(cell -> Math.abs(cell - middle)))
            .orElseThrow(
                () -> new IllegalStateException("A leaf " + cells + " cells long cannot grow"));
    return new Axis(List.of(List.of(repeated + 1)), true);
  }

  static boolean clean(final List<Map<String, Object>> cubes, final double at, final int axis) {
    for (final Map<String, Object> cube : cubes) {
      final Span extent = extent(cube, axis);
      if (extent.from() >= at || extent.to() <= at) {
        continue;
      }
      if (CellSlicer.rotated(cube) || cube.containsKey(FIXED) || extent.length() < SHORTEST) {
        return false;
      }
    }
    return true;
  }

  static List<Map<String, Object>> stretched(
      final List<Map<String, Object>> cubes, final int axis, final int seam) {
    final double at = seam * (double) LeafSize.CELL;
    final List<Map<String, Object>> out = new ArrayList<>();
    for (final Map<String, Object> cube : cubes) {
      final Span extent = extent(cube, axis);
      if (extent.to() <= at) {
        out.add(cube);
        continue;
      }
      final Map<String, Object> moved = new LinkedHashMap<>(cube);
      moved.put("to", shifted(cube.get("to"), axis));
      if (extent.from() >= at) {
        moved.put("from", shifted(cube.get("from"), axis));
        if (cube.get("origin") != null) {
          moved.put("origin", shifted(cube.get("origin"), axis));
        }
      }
      out.add(moved);
    }
    return out;
  }

  private static long fixedIn(
      final List<Map<String, Object>> cubes, final int cell, final int axis) {
    final double from = cell * (double) LeafSize.CELL;
    return cubes.stream()
        .filter(cube -> cube.containsKey(FIXED))
        .map(cube -> extent(cube, axis))
        .filter(extent -> extent.from() < from + LeafSize.CELL && extent.to() > from)
        .count();
  }

  private static Span extent(final Map<String, Object> cube, final int axis) {
    return new Span(
        Py.d(Docs.list(cube.get("from")).get(axis)), Py.d(Docs.list(cube.get("to")).get(axis)));
  }

  private static List<Object> shifted(final Object point, final int axis) {
    final List<Object> moved = new ArrayList<>(Docs.list(point));
    moved.set(axis, Py.rounded(Py.d(moved.get(axis)) + LeafSize.CELL));
    return moved;
  }
}
