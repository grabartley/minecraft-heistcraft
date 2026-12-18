package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class CreepPart implements LeafPart {

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final String material = Spec.text(spec, "material");
    final double height = Spec.number(spec, "height", size, 8);
    final double proud = Spec.number(spec, "proud", size, 0.35);
    final List<double[]> edge = edge(spec.get("edge"));
    final List<Map<String, Object>> cubes = new ArrayList<>();
    double along = 0;
    for (int i = 0; along < size.wide(); i++) {
      final double[] step = edge.get(i % edge.size());
      final double to = Math.min(size.wide(), along + step[0]);
      final double top = Math.max(1, Math.rint(height * step[1] * 2) / 2);
      cubes.add(Cubes.through(material, proud, new Span(0, top), new Span(along, to)));
      along = to;
    }
    return cubes;
  }

  static List<double[]> edge(final Object raw) {
    if (!(raw instanceof List<?> steps) || steps.isEmpty()) {
      throw new IllegalArgumentException("A creep part needs an edge of [width, share] steps");
    }
    final List<double[]> edge = new ArrayList<>();
    for (final Object step : steps) {
      if (!(step instanceof List<?> pair)
          || pair.size() != 2
          || !(pair.get(0) instanceof Number width)
          || !(pair.get(1) instanceof Number share)
          || width.doubleValue() <= 0
          || share.doubleValue() < 0
          || share.doubleValue() > 1) {
        throw new IllegalArgumentException(
            "A creep step is [width, share], with a share from 0 to 1: " + step);
      }
      edge.add(new double[] {width.doubleValue(), share.doubleValue()});
    }
    return edge;
  }
}
