package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class PortholePart implements LeafPart {

  private static final Span PANE = new Span(1, 2);

  @Override
  public boolean stretches() {
    return false;
  }

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final double radius = Spec.number(spec, "size", size, 10) / 2;
    final double inner = radius - Spec.number(spec, "rim", size, 2);
    final double y = Spec.number(spec, "y", size, size.high() * 2 / 3);
    final double up = y < 0 ? size.high() + y : y;
    final double along = size.wide() / 2;
    final double proud = Spec.number(spec, "proud", size, 0.45);
    final String rim = Spec.text(spec, "material");
    fits(layout, up, along, radius);
    final List<Map<String, Object>> cubes = new ArrayList<>();
    final List<Circle.Band> bands = Circle.bands(up, radius, inner);
    for (final Circle.Band band : bands) {
      for (final Span across : Circle.across(band, along)) {
        cubes.add(Cubes.through(rim, proud, band.up(), across));
      }
    }
    for (final Circle.Band hidden : Circle.hidden(bands)) {
      if (hidden.inner() == 0) {
        continue;
      }
      final Span opening = Span.around(along, 2 * hidden.inner());
      cubes.add(Cubes.hole(hidden.up(), opening));
      cubes.add(
          Cubes.keeping(
              Cubes.cube(DoorMaterials.GLASS, PANE, hidden.up(), opening), Cubes.BROAD_FACES));
    }
    cubes.addAll(glint(spec, size, up, along, inner));
    final Map<String, Object> bolts = Spec.child(spec, "bolts");
    if (!bolts.isEmpty()) {
      cubes.addAll(bolts(bolts, size, proud, up, along, (radius + inner) / 2));
    }
    return cubes;
  }

  static void fits(
      final LeafLayout layout, final double up, final double along, final double radius) {
    final Span tall = Span.around(up, 2 * radius);
    final Span wide = Span.around(along, 2 * radius);
    final Span openUp = layout.openingUp();
    final Span openAlong = layout.openingAlong();
    final boolean inside =
        tall.from() >= openUp.from()
            && tall.to() <= openUp.to()
            && wide.from() >= openAlong.from()
            && wide.to() <= openAlong.to()
            && layout.rails().stream()
                .noneMatch(rail -> rail.to() > tall.from() && rail.from() < tall.to());
    if (!inside) {
      throw new IllegalArgumentException(
          "A porthole "
              + 2 * radius
              + " across at "
              + up
              + " does not fit a leaf "
              + layout.size().id());
    }
  }

  static List<Map<String, Object>> glint(
      final Map<String, Object> spec,
      final LeafSize size,
      final double up,
      final double along,
      final double inner) {
    final GlintPart.Group group =
        new GlintPart.Group(
            (int) Spec.number(spec, "longs", size, 1),
            (int) Spec.number(spec, "shorts", size, 1),
            false);
    final double half = GlintPart.LONG * group.longs() / 2;
    final List<Map<String, Object>> strokes =
        GlintPart.group(
            group,
            new Span(PANE.from() - GlintPart.CLEAR, PANE.to() + GlintPart.CLEAR),
            up + half,
            along - half,
            false);
    return strokes.stream().filter(stroke -> insideCircle(stroke, up, along, inner)).toList();
  }

  static boolean insideCircle(
      final Map<String, Object> cube, final double up, final double along, final double radius) {
    final List<Object> from = Docs.list(cube.get("from"));
    final List<Object> to = Docs.list(cube.get("to"));
    for (final Object y : List.of(from.get(1), to.get(1))) {
      for (final Object z : List.of(from.get(2), to.get(2))) {
        if (Math.hypot(Py.d(y) - up, Py.d(z) - along) > radius) {
          return false;
        }
      }
    }
    return true;
  }

  static List<Map<String, Object>> bolts(
      final Map<String, Object> spec,
      final LeafSize size,
      final double base,
      final double up,
      final double along,
      final double reach) {
    final int count = (int) Spec.number(spec, "count", size, 4);
    final double side = Spec.number(spec, "size", size, 1);
    final String material = Spec.text(spec, "material");
    final double proud = Spec.number(spec, "proud", size, 0.15);
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      final double angle = Math.PI / 4 + 2 * Math.PI * i / count;
      cubes.add(
          Cubes.through(
              material,
              base,
              proud,
              Span.around(Math.rint((up + reach * Math.sin(angle)) * 2) / 2, side),
              Span.around(Math.rint((along + reach * Math.cos(angle)) * 2) / 2, side)));
    }
    return cubes;
  }
}
