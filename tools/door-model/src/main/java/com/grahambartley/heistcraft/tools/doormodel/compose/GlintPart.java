package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class GlintPart implements LeafPart {

  static final double CLEAR = 0.05;
  static final double LONG = 3;
  private static final double SHORT = 2;
  private static final double SHORT_START = 5;

  record Group(int longs, int shorts, boolean thick) {}

  @Override
  public boolean stretches() {
    return false;
  }

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final List<Double> pane = Rule.numbers(spec.get("depth"), size);
    final Span depth =
        pane.size() == 2
            ? new Span(pane.get(0) - CLEAR, pane.get(1) + CLEAR)
            : new Span(1 - CLEAR, 2 + CLEAR);
    final Group group =
        new Group(
            (int) Spec.number(spec, "longs", size, 4),
            (int) Spec.number(spec, "shorts", size, 3),
            Spec.number(spec, "thick", size, 1) > 0);
    final double inset = Spec.number(spec, "inset", size, 1);
    final boolean atHandle = Spec.text(spec, "corner", "hinge").equals("handle");
    final double start =
        atHandle ? layout.openingAlong().to() - inset : layout.openingAlong().from() + inset;
    return group(group, depth, layout.openingUp().to() - inset, start, atHandle);
  }

  static List<Map<String, Object>> group(
      final Group group,
      final Span depth,
      final double top,
      final double start,
      final boolean atHandle) {
    final double low = top - LONG * group.longs();
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (int i = 0; i < group.longs(); i++) {
      for (int stroke = 0; stroke < (group.thick() ? 2 : 1); stroke++) {
        cubes.add(
            stroke(
                DoorMaterials.GLINT_LONG,
                depth,
                low + LONG * i,
                LONG * i + stroke,
                LONG,
                start,
                atHandle));
      }
    }
    for (int i = 0; i < group.shorts(); i++) {
      cubes.add(
          stroke(
              DoorMaterials.GLINT_SHORT,
              depth,
              low + SHORT * i,
              SHORT_START + SHORT * i,
              SHORT,
              start,
              atHandle));
    }
    return cubes;
  }

  private static Map<String, Object> stroke(
      final String material,
      final Span depth,
      final double low,
      final double out,
      final double side,
      final double start,
      final boolean atHandle) {
    final Span along =
        atHandle
            ? new Span(start - out - side, start - out)
            : new Span(start + out, start + out + side);
    return Cubes.cube(material, depth, new Span(low, low + side), along);
  }
}
