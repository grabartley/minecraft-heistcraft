package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class FramePart implements LeafPart {

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final String material = Spec.text(spec, "material");
    final String stiles = Spec.text(spec, "stileMaterial", material);
    final double proud = Spec.number(spec, "proud", size, 0.3);
    final Span whole = new Span(0, size.high());
    final Span between = layout.openingAlong();
    final List<Map<String, Object>> cubes = new ArrayList<>();
    if (layout.stile() > 0) {
      cubes.add(Cubes.through(stiles, proud, whole, new Span(0, layout.stile())));
      cubes.add(
          Cubes.through(stiles, proud, whole, new Span(size.wide() - layout.stile(), size.wide())));
    }
    if (layout.bottomRail() > 0) {
      cubes.add(Cubes.through(material, proud, new Span(0, layout.bottomRail()), between));
    }
    if (layout.topRail() > 0) {
      cubes.add(
          Cubes.through(
              material, proud, new Span(size.high() - layout.topRail(), size.high()), between));
    }
    return cubes;
  }
}
