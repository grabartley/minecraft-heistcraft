package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.List;
import java.util.Map;

public final class StandTurn {

  private StandTurn() {}

  public static void apply(
      final Map<String, Object> cube, final long hingeX, final double degrees, final boolean turn) {
    final Object rotation = cube.get("rotation");
    final List<Object> angles = Py.truthy(rotation) ? Docs.list(rotation) : List.of(0L, 0L, 0L);
    if (angles.stream().noneMatch(Py::truthy)) {
      cube.put("origin", Docs.numbers(hingeX, 16L, Docs.list(cube.get("from")).get(2)));
      cube.put("rotation", Docs.numbers(0L, 0L, turn ? -degrees : degrees));
      return;
    }
    if (degrees != 90) {
      cube.put("hidden", true);
      return;
    }
    final long sign = turn ? -1 : 1;
    final List<Object> a = lift(Docs.list(cube.get("from")), hingeX, sign);
    final List<Object> b = lift(Docs.list(cube.get("to")), hingeX, sign);
    cube.put("from", Corners.low(a, b));
    cube.put("to", Corners.high(a, b));
    cube.put("origin", lift(Docs.list(cube.get("origin")), hingeX, sign));
    cube.put(
        "rotation",
        Docs.numbers(angles.stream().filter(Py::truthy).findFirst().orElseThrow(), 0L, 0L));
  }

  private static List<Object> lift(final List<Object> point, final long hingeX, final long sign) {
    return Docs.numbers(
        Py.add(hingeX, Py.mul(sign, Py.sub(16L, point.get(1)))),
        Py.add(16L, Py.mul(sign, Py.sub(point.get(0), hingeX))),
        point.get(2));
  }
}
