package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.List;
import java.util.Map;

record Studs(String material, double side, double proud, double spacing) {

  static Studs of(final Map<String, Object> spec, final LeafSize size) {
    return new Studs(
        Spec.text(spec, "material"),
        Spec.number(spec, "size", size, 1),
        Spec.number(spec, "proud", size, 0.15),
        Spec.number(spec, "spacing", size, 6));
  }

  List<Map<String, Object>> at(final double base, final double up, final double along) {
    return Cubes.bothFaces(material, base, proud, Span.around(up, side), Span.around(along, side));
  }

  static double snapped(final double at) {
    return Math.rint(at * 2) / 2;
  }
}
