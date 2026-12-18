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

public record LeafSeams(LeafSeams.Axis rows, LeafSeams.Axis columns) {

  static final int UP = 1;
  static final int ALONG = 2;
  static final String FIXED = "fixed";
  static final String RUN = "run";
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

  public static LeafSeams of(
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
    return new LeafSeams(rows, columns);
  }

  static Map<String, Object> fixed(final Map<String, Object> cube) {
    final Map<String, Object> fixed = new LinkedHashMap<>(cube);
    fixed.put(FIXED, true);
    return fixed;
  }

  static Map<String, Object> run(final Map<String, Object> cube) {
    final Map<String, Object> run = new LinkedHashMap<>(cube);
    run.put(RUN, true);
    return run;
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
            .filter(cell -> tiles(cubes, cell, axis))
            .min(Comparator.comparingInt(cell -> Math.abs(cell - middle)))
            .orElseThrow(
                () ->
                    new IllegalStateException(
                        "A leaf "
                            + cells
                            + " cells long has no clean seam and no cell that repeats cleanly"));
    return new Axis(List.of(List.of(repeated + 1)), true);
  }

  static boolean clean(final List<Map<String, Object>> cubes, final double at, final int axis) {
    if (inRun(cubes, at, axis)) {
      return false;
    }
    for (final Span feature : features(cubes, axis)) {
      if (feature.from() < at && feature.to() > at) {
        return false;
      }
    }
    for (final Map<String, Object> cube : cubes) {
      final Span extent = extent(cube, axis);
      if (extent.from() >= at || extent.to() <= at) {
        continue;
      }
      if (CellSlicer.rotated(cube) || cube.containsKey(FIXED) || extent.length() <= SHORTEST) {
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
      if (extent.from() >= at) {
        out.add(moved(cube, axis, LeafSize.CELL));
        continue;
      }
      final Map<String, Object> grown = new LinkedHashMap<>(cube);
      grown.put("to", shifted(cube.get("to"), axis, LeafSize.CELL));
      out.add(grown);
    }
    return out;
  }

  static boolean tiles(final List<Map<String, Object>> cubes, final int cell, final int axis) {
    final double low = cell * (double) LeafSize.CELL;
    final double high = low + LeafSize.CELL;
    final List<String> lowCuts = new ArrayList<>();
    final List<String> highCuts = new ArrayList<>();
    for (final Map<String, Object> cube : cubes) {
      final Span extent = extent(cube, axis);
      if (extent.to() <= low || extent.from() >= high) {
        continue;
      }
      if (cube.containsKey(FIXED)) {
        return false;
      }
      final boolean cutLow = extent.from() < low;
      final boolean cutHigh = extent.to() > high;
      if (cutLow && !cutHigh) {
        lowCuts.add(moved(cube, axis, -low).toString());
      } else if (cutHigh && !cutLow) {
        highCuts.add(moved(cube, axis, -high).toString());
      }
    }
    return lowCuts.stream().sorted().toList().equals(highCuts.stream().sorted().toList());
  }

  static boolean inRun(final List<Map<String, Object>> cubes, final double at, final int axis) {
    boolean below = false;
    boolean above = false;
    for (final Map<String, Object> cube : cubes) {
      final Span extent = extent(cube, axis);
      if (!cube.containsKey(RUN) || extent.length() > SHORTEST) {
        continue;
      }
      below |= extent.to() <= at && extent.to() > at - LeafSize.CELL;
      above |= extent.from() >= at && extent.from() < at + LeafSize.CELL;
    }
    return below && above;
  }

  static List<Span> features(final List<Map<String, Object>> cubes, final int axis) {
    final List<Map<String, Object>> fixed =
        cubes.stream().filter(cube -> cube.containsKey(FIXED)).toList();
    final int[] group = IntStream.range(0, fixed.size()).toArray();
    for (int i = 0; i < fixed.size(); i++) {
      for (int j = i + 1; j < fixed.size(); j++) {
        if (touch(fixed.get(i), fixed.get(j))) {
          group[root(group, j)] = root(group, i);
        }
      }
    }
    final Map<Integer, Span> features = new LinkedHashMap<>();
    for (int i = 0; i < fixed.size(); i++) {
      features.merge(
          root(group, i),
          extent(fixed.get(i), axis),
          (a, b) -> new Span(Math.min(a.from(), b.from()), Math.max(a.to(), b.to())));
    }
    return List.copyOf(features.values());
  }

  private static boolean touch(final Map<String, Object> a, final Map<String, Object> b) {
    for (int axis = 0; axis < 3; axis++) {
      final Span one = extent(a, axis);
      final Span other = extent(b, axis);
      if (one.from() > other.to() || other.from() > one.to()) {
        return false;
      }
    }
    return true;
  }

  private static int root(final int[] group, final int at) {
    int root = at;
    while (group[root] != root) {
      root = group[root];
    }
    return root;
  }

  private static Span extent(final Map<String, Object> cube, final int axis) {
    return new Span(
        Py.d(Docs.list(cube.get("from")).get(axis)), Py.d(Docs.list(cube.get("to")).get(axis)));
  }

  private static Map<String, Object> moved(
      final Map<String, Object> cube, final int axis, final double by) {
    final Map<String, Object> moved = new LinkedHashMap<>(cube);
    moved.put("from", shifted(cube.get("from"), axis, by));
    moved.put("to", shifted(cube.get("to"), axis, by));
    if (cube.get("origin") != null) {
      moved.put("origin", shifted(cube.get("origin"), axis, by));
    }
    return moved;
  }

  private static List<Object> shifted(final Object point, final int axis, final double by) {
    final List<Object> moved = new ArrayList<>(Docs.list(point));
    moved.set(axis, Py.rounded(Py.d(moved.get(axis)) + by));
    return moved;
  }
}
