package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Cubes {

  public static final double FRONT = 0;
  public static final double BACK = 3;
  public static final List<String> BROAD_FACES = List.of("west", "east");

  private Cubes() {}

  public static Map<String, Object> cube(
      final String material, final Span depth, final Span up, final Span along) {
    final Map<String, Object> cube = new LinkedHashMap<>();
    cube.put("name", material);
    cube.put("from", point(depth.from(), up.from(), along.from()));
    cube.put("to", point(depth.to(), up.to(), along.to()));
    return cube;
  }

  public static Map<String, Object> through(
      final String material, final double proud, final Span up, final Span along) {
    return through(material, 0, proud, up, along);
  }

  public static Map<String, Object> through(
      final String material,
      final double base,
      final double proud,
      final Span up,
      final Span along) {
    return cube(material, new Span(FRONT - base - proud, BACK + base + proud), up, along);
  }

  public static List<Map<String, Object>> bothFaces(
      final String material,
      final double base,
      final double proud,
      final Span up,
      final Span along) {
    return List.of(
        cube(material, new Span(FRONT - base - proud, FRONT - base), up, along),
        cube(material, new Span(BACK + base, BACK + base + proud), up, along));
  }

  public static Map<String, Object> keeping(
      final Map<String, Object> cube, final List<String> faces) {
    cube.put("keep", List.copyOf(faces));
    return cube;
  }

  public static Map<String, Object> carved(final Map<String, Object> cube) {
    cube.put(Carving.CARVED, true);
    return cube;
  }

  public static Map<String, Object> hole(final Span up, final Span along) {
    return cube(Carving.HOLE, new Span(FRONT, BACK), up, along);
  }

  public static Map<String, Object> turned(final Map<String, Object> cube, final double degrees) {
    final List<Object> from = Docs.list(cube.get("from"));
    final List<Object> to = Docs.list(cube.get("to"));
    return turned(
        cube,
        degrees,
        (Py.d(from.get(1)) + Py.d(to.get(1))) / 2,
        (Py.d(from.get(2)) + Py.d(to.get(2))) / 2);
  }

  public static Map<String, Object> turned(
      final Map<String, Object> cube, final double degrees, final double up, final double along) {
    final List<Object> from = Docs.list(cube.get("from"));
    final List<Object> to = Docs.list(cube.get("to"));
    cube.put("origin", point((Py.d(from.get(0)) + Py.d(to.get(0))) / 2, up, along));
    cube.put("rotation", point(degrees, 0, 0));
    return cube;
  }

  public static Map<String, Object> across(final Map<String, Object> cube, final double by) {
    if (by == 0) {
      return cube;
    }
    final Map<String, Object> moved = new LinkedHashMap<>(cube);
    for (final String key : List.of("from", "to", "origin")) {
      if (cube.get(key) != null) {
        final List<Object> point = Docs.list(cube.get(key));
        moved.put(key, point(Py.d(point.get(0)) + by, Py.d(point.get(1)), Py.d(point.get(2))));
      }
    }
    return moved;
  }

  private static List<Object> point(final double x, final double y, final double z) {
    final List<Object> point = new ArrayList<>();
    point.add(Py.rounded(x));
    point.add(Py.rounded(y));
    point.add(Py.rounded(z));
    return point;
  }
}
