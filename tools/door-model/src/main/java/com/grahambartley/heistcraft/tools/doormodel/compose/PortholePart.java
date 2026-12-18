package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class PortholePart implements LeafPart {

  private static final Span PANE = new Span(1, 2);

  record Band(Span up, double outer, double inner) {}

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
    for (final Band band : bands(up, radius, inner, 1)) {
      final Span across = Span.around(along, 2 * band.outer());
      cubes.add(Cubes.hole(band.up(), across));
      if (band.inner() == 0) {
        cubes.add(Cubes.through(rim, proud, band.up(), across));
        continue;
      }
      cubes.add(
          Cubes.through(rim, proud, band.up(), new Span(across.from(), along - band.inner())));
      cubes.add(Cubes.through(rim, proud, band.up(), new Span(along + band.inner(), across.to())));
      cubes.add(
          Cubes.keeping(
              Cubes.cube(
                  DoorMaterials.GLASS, PANE, band.up(), Span.around(along, 2 * band.inner())),
              Cubes.BROAD_FACES));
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

  static List<Band> bands(
      final double centre, final double radius, final double inner, final double step) {
    final List<Band> bands = new ArrayList<>();
    for (double from = centre - radius; from < centre + radius - 1e-9; from += step) {
      final double to = Math.min(from + step, centre + radius);
      final double reach = Math.abs((from + to) / 2 - centre);
      final double outer = half(radius, reach);
      final double hollow = reach < inner ? half(inner, reach) : 0;
      final Band last = bands.isEmpty() ? null : bands.get(bands.size() - 1);
      if (last != null && last.outer() == outer && last.inner() == hollow) {
        bands.set(bands.size() - 1, new Band(new Span(last.up().from(), to), outer, hollow));
      } else {
        bands.add(new Band(new Span(from, to), outer, hollow));
      }
    }
    return bands;
  }

  private static double half(final double radius, final double reach) {
    return Math.rint(Math.sqrt(radius * radius - reach * reach) * 2) / 2;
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
      cubes.addAll(
          Cubes.bothFaces(
              material,
              base,
              proud,
              Span.around(Math.rint((up + reach * Math.sin(angle)) * 2) / 2, side),
              Span.around(Math.rint((along + reach * Math.cos(angle)) * 2) / 2, side)));
    }
    return cubes;
  }
}
