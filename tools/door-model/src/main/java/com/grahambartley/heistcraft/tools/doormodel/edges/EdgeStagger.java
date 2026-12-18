package com.grahambartley.heistcraft.tools.doormodel.edges;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class EdgeStagger {

  static final double STEP = 0.04;
  static final double NEAR = 0.3;

  public record Edge(int axis, boolean high, int depth, double front) {

    public Edge {
      if (axis == depth) {
        throw new IllegalArgumentException("An edge runs along the leaf, not through it");
      }
    }

    public static Edge slicedCell(final int axis, final boolean high) {
      return new Edge(axis, high, 0, 0);
    }
  }

  private record Placed(Map<String, Object> element, int depth) {}

  private EdgeStagger() {}

  public static List<Edge> outerEdges(final String seg, final String col, final String side) {
    final String lowEnd = side.equals("left") ? "first" : "last";
    final String highEnd = side.equals("left") ? "last" : "first";
    final List<Edge> edges = new ArrayList<>();
    if (col.equals(lowEnd) || col.equals("only")) {
      edges.add(Edge.slicedCell(2, false));
    }
    if (col.equals(highEnd) || col.equals("only")) {
      edges.add(Edge.slicedCell(2, true));
    }
    if (seg.equals("bottom") || seg.equals("flap")) {
      edges.add(Edge.slicedCell(1, false));
    }
    if (seg.equals("top")) {
      edges.add(Edge.slicedCell(1, true));
    }
    return edges;
  }

  @SuppressWarnings("unchecked")
  public static boolean stagger(final List<Map<String, Object>> elements, final Edge edge) {
    final int axis = edge.axis();
    final boolean high = edge.high();
    final List<Placed> placed = new ArrayList<>();
    boolean changed = false;
    final List<Map<String, Object>> resting =
        elements.stream()
            .filter(e -> restsOn(e, axis, high))
            .sorted(
                Comparator.comparingDouble((Map<String, Object> e) -> width(e, edge.depth()))
                    .reversed())
            .toList();
    for (final Map<String, Object> element : resting) {
      int deepest = 0;
      for (final Placed p : placed) {
        if (overlaps(p.element(), element, edge)) {
          deepest = Math.max(deepest, p.depth());
        }
      }
      final int depth = 1 + deepest;
      final boolean proud =
          Py.d(((List<Object>) element.get("from")).get(edge.depth())) < edge.front();
      placed.add(new Placed(element, depth));
      final Object inset = proud || depth > 1 ? Py.round(depth * STEP, 2) : (Object) 0L;
      Object end = high ? Py.sub(16L, inset) : inset;
      if (Py.d(inset) == 0) {
        end = high ? 16L : 0L;
      }
      final List<Object> current = (List<Object>) element.get(high ? "to" : "from");
      if (!Py.eq(current.get(axis), end)) {
        current.set(axis, end);
        changed = true;
      }
    }
    return changed;
  }

  @SuppressWarnings("unchecked")
  static boolean overlaps(
      final Map<String, Object> a, final Map<String, Object> b, final Edge edge) {
    final int other = 3 - edge.axis() - edge.depth();
    final List<Object> af = (List<Object>) a.get("from");
    final List<Object> at = (List<Object>) a.get("to");
    final List<Object> bf = (List<Object>) b.get("from");
    final List<Object> bt = (List<Object>) b.get("to");
    for (final int k : new int[] {edge.depth(), other}) {
      if (!(Py.d(af.get(k)) < Py.d(bt.get(k)) && Py.d(bf.get(k)) < Py.d(at.get(k)))) {
        return false;
      }
    }
    return true;
  }

  @SuppressWarnings("unchecked")
  static boolean restsOn(final Map<String, Object> element, final int axis, final boolean high) {
    final String face = endFace(axis, high);
    if (element.containsKey("rotation")
        || !((Map<String, Object>) element.get("faces")).containsKey(face)) {
      return false;
    }
    final double end = Py.d(((List<Object>) element.get(high ? "to" : "from")).get(axis));
    return Math.abs(end - (high ? 16 : 0)) < NEAR;
  }

  @SuppressWarnings("unchecked")
  static double width(final Map<String, Object> element, final int depth) {
    return Py.d(((List<Object>) element.get("to")).get(depth))
        - Py.d(((List<Object>) element.get("from")).get(depth));
  }

  private static String endFace(final int axis, final boolean high) {
    return switch (axis) {
      case 0 -> high ? "east" : "west";
      case 1 -> high ? "up" : "down";
      default -> high ? "south" : "north";
    };
  }
}
