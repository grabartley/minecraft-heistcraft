package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class RailsPart implements LeafPart {

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final String material = Spec.text(spec, "material");
    final String mullions = Spec.text(spec, "mullionMaterial", material);
    final double proud = Spec.number(spec, "proud", layout.size(), 0.3);
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (final Span rail : layout.rails()) {
      cubes.add(Cubes.through(material, proud, rail, layout.openingAlong()));
    }
    for (final Span mullion : layout.mullions()) {
      for (final Span gap : LeafLayout.between(layout.openingUp(), layout.rails())) {
        cubes.add(Cubes.through(mullions, proud, gap, mullion));
      }
    }
    return cubes;
  }
}
