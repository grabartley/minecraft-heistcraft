package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.List;
import java.util.Map;

public final class SlabPart implements LeafPart {

  static final double TUCK = 0.5;
  private static final List<String> BROAD_FACES = List.of("west", "east");

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final List<Double> depth = Rule.numbers(spec.get("depth"), size);
    final Span through =
        depth.size() == 2
            ? new Span(depth.get(0), depth.get(1))
            : new Span(Cubes.FRONT, Cubes.BACK);
    final String material = Spec.text(spec, "material");
    if (!Spec.text(spec, "within", "leaf").equals("frame")) {
      if (spec.containsKey("rows")) {
        throw new IllegalArgumentException("A slab fills rows only within the frame");
      }
      return List.of(
          Cubes.carved(
              Cubes.cube(material, through, new Span(0, size.high()), new Span(0, size.wide()))));
    }
    return List.of(
        Cubes.carved(
            Cubes.keeping(
                Cubes.cube(
                    material,
                    through,
                    tucked(layout.rowsUp(Spec.text(spec, "rows", "all")), size.high()),
                    tucked(layout.openingAlong(), size.wide())),
                BROAD_FACES)));
  }

  static Span tucked(final Span opening, final double whole) {
    return new Span(
        opening.from() > 0 ? opening.from() - TUCK : 0,
        opening.to() < whole ? opening.to() + TUCK : whole);
  }
}
