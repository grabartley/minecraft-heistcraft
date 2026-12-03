package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.util.List;
import java.util.Map;

final class PartCubes {

  private PartCubes() {}

  static double from(final Map<String, Object> cube, final int axis) {
    return Py.d(Docs.list(cube.get("from")).get(axis));
  }

  static double to(final Map<String, Object> cube, final int axis) {
    return Py.d(Docs.list(cube.get("to")).get(axis));
  }

  static List<Map<String, Object>> named(
      final List<Map<String, Object>> cubes, final String material) {
    return cubes.stream().filter(cube -> material.equals(cube.get("name"))).toList();
  }
}
