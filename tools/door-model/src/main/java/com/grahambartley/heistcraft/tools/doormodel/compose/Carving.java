package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Carving {

  static final String CARVED = "carved";
  static final String HOLE = "hole";
  private static final int UP = 1;
  private static final int ALONG = 2;

  private Carving() {}

  public static List<Map<String, Object>> carve(final List<Map<String, Object>> cubes) {
    final List<Map<String, Object>> holes =
        cubes.stream().filter(cube -> HOLE.equals(cube.get("name"))).toList();
    final List<Map<String, Object>> out = new ArrayList<>();
    for (final Map<String, Object> cube : cubes) {
      if (HOLE.equals(cube.get("name"))) {
        continue;
      }
      if (!cube.containsKey(CARVED)) {
        out.add(cube);
        continue;
      }
      final Map<String, Object> whole = new LinkedHashMap<>(cube);
      whole.remove(CARVED);
      List<Map<String, Object>> pieces = List.of(whole);
      for (final Map<String, Object> hole : holes) {
        final List<Map<String, Object>> next = new ArrayList<>();
        pieces.forEach(piece -> next.addAll(without(piece, hole)));
        pieces = next;
      }
      out.addAll(pieces);
    }
    return out;
  }

  static List<Map<String, Object>> without(
      final Map<String, Object> cube, final Map<String, Object> hole) {
    final Span up = span(cube, UP);
    final Span along = span(cube, ALONG);
    final Span holeUp = span(hole, UP);
    final Span holeAlong = span(hole, ALONG);
    if (holeUp.from() >= up.to()
        || holeUp.to() <= up.from()
        || holeAlong.from() >= along.to()
        || holeAlong.to() <= along.from()) {
      return List.of(cube);
    }
    final Span middle =
        new Span(Math.max(up.from(), holeUp.from()), Math.min(up.to(), holeUp.to()));
    final List<Map<String, Object>> pieces = new ArrayList<>();
    add(pieces, cube, new Span(up.from(), middle.from()), along);
    add(pieces, cube, new Span(middle.to(), up.to()), along);
    add(pieces, cube, middle, new Span(along.from(), Math.max(along.from(), holeAlong.from())));
    add(pieces, cube, middle, new Span(Math.min(along.to(), holeAlong.to()), along.to()));
    return pieces;
  }

  private static void add(
      final List<Map<String, Object>> pieces,
      final Map<String, Object> cube,
      final Span up,
      final Span along) {
    if (up.length() <= 0 || along.length() <= 0) {
      return;
    }
    final Map<String, Object> piece = new LinkedHashMap<>(cube);
    final List<Object> from = new ArrayList<>(Docs.list(cube.get("from")));
    final List<Object> to = new ArrayList<>(Docs.list(cube.get("to")));
    from.set(UP, Py.rounded(up.from()));
    to.set(UP, Py.rounded(up.to()));
    from.set(ALONG, Py.rounded(along.from()));
    to.set(ALONG, Py.rounded(along.to()));
    piece.put("from", from);
    piece.put("to", to);
    pieces.add(piece);
  }

  private static Span span(final Map<String, Object> cube, final int axis) {
    return new Span(
        Py.d(Docs.list(cube.get("from")).get(axis)), Py.d(Docs.list(cube.get("to")).get(axis)));
  }
}
