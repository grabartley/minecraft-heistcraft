package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class CreepPart implements LeafPart {

  @Override
  public boolean stretches() {
    return false;
  }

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
    final List<double[]> edge = Spec.tuples(raw, 2, "a step of [width, share]");
    if (edge.isEmpty()
        || edge.stream().anyMatch(step -> step[0] <= 0 || step[1] < 0 || step[1] > 1)) {
      throw new IllegalArgumentException(
          "A creep edge needs steps of a positive width and a share from 0 to 1: " + raw);
    }
    return edge;
  }
}
