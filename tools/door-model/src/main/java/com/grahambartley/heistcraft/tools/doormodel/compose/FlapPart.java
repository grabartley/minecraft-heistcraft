package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.List;
import java.util.Map;

public final class FlapPart implements LeafPart {

  static final Span OPENING = new Span(5, 11);
  static final double OPENING_HIGH = 7;

  @Override
  public boolean stretches() {
    return false;
  }

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final double column = Spec.number(spec, "column", size, -1);
    if (column < 0 || column >= size.width() || column != Math.rint(column)) {
      throw new IllegalArgumentException(
          "A flap sits in one column of a leaf " + size.id() + ", not " + column);
    }
    final String material = Spec.text(spec, "material");
    final double border = Spec.number(spec, "border", size, 2);
    final double proud = Spec.number(spec, "proud", size, 0.45);
    final double cell = column * LeafSize.CELL;
    final Span along = new Span(cell + OPENING.from(), cell + OPENING.to());
    final Span up = new Span(0, OPENING_HIGH);
    final Span lintel = new Span(OPENING_HIGH, OPENING_HIGH + border);
    return List.of(
        Cubes.hole(up, along),
        Cubes.through(material, proud, up, new Span(along.from() - border, along.from())),
        Cubes.through(material, proud, up, new Span(along.to(), along.to() + border)),
        Cubes.through(
            material, proud, lintel, new Span(along.from() - border, along.to() + border)));
  }
}
